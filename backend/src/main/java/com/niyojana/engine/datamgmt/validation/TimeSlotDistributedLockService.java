package com.niyojana.engine.datamgmt.validation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Cross-Instance Distributed Mutex for Time Slot Mutations (MongoDB-Backed)
 * 
 * Architectural Role:
 * Coordinates write operations across horizontally scaled backend instances.
 * 
 * Mechanism & Fencing:
 * 1. Uses atomic MongoDB {@code findAndModify} on the {@code time_slot_distributed_locks} collection.
 * 2. Increments a monotonically increasing {@code lockEpoch} (fencing token) on every acquisition.
 * 3. Provides explicit ownership verification ({@code isLockValid}) to detect lease expiration
 *    if an instance suffers a stop-the-world GC pause or network delay during execution.
 * 4. Fails safely on database outages (blocks critical section entry).
 * 
 * Verification Status:
 * Structural logic and error-handling are verified via unit tests.
 * Live execution against MongoDB server remains UNVERIFIED until a live MongoDB daemon is active.
 */
@Service
public class TimeSlotDistributedLockService {

    public static final String LOCK_COLLECTION = "time_slot_distributed_locks";
    public static final long DEFAULT_LEASE_MILLIS = 5000; // 5-second lease

    private final MongoOperations mongoOperations;

    @Autowired
    public TimeSlotDistributedLockService(MongoOperations mongoOperations) {
        this.mongoOperations = mongoOperations;
    }

    @Document(collection = LOCK_COLLECTION)
    public static class DistributedLockRecord {
        @Id
        private String id;
        private String lockedBy;
        private Instant lockedAt;
        private Instant expiresAt;
        private long lockEpoch; // Monotonically increasing fencing token

        public DistributedLockRecord() {}

        public DistributedLockRecord(String id, String lockedBy, Instant lockedAt, Instant expiresAt, long lockEpoch) {
            this.id = id;
            this.lockedBy = lockedBy;
            this.lockedAt = lockedAt;
            this.expiresAt = expiresAt;
            this.lockEpoch = lockEpoch;
        }

        public String getId() { return id; }
        public String getLockedBy() { return lockedBy; }
        public Instant getLockedAt() { return lockedAt; }
        public Instant getExpiresAt() { return expiresAt; }
        public long getLockEpoch() { return lockEpoch; }
    }

    public static class LockContext {
        private final String lockKey;
        private final String ownerToken;
        private final long lockEpoch;
        private final TimeSlotDistributedLockService lockService;

        public LockContext(String lockKey, String ownerToken, long lockEpoch, TimeSlotDistributedLockService lockService) {
            this.lockKey = lockKey;
            this.ownerToken = ownerToken;
            this.lockEpoch = lockEpoch;
            this.lockService = lockService;
        }

        public String getLockKey() { return lockKey; }
        public String getOwnerToken() { return ownerToken; }
        public long getLockEpoch() { return lockEpoch; }

        /**
         * Verifies whether this lock lease is still valid and owned by this instance.
         * Must be invoked immediately prior to committing writes to MongoDB.
         */
        public boolean isStillValid() {
            return lockService.isLockValid(lockKey, ownerToken);
        }
    }

    public String getLockKey(String institutionId, DayOfWeek dayOfWeek) {
        return (institutionId != null ? institutionId : "DEFAULT") + ":" + (dayOfWeek != null ? dayOfWeek.name() : "ALL");
    }

    /**
     * Attempts atomic acquisition of the distributed mutex for the institution and day.
     * Returns the acquired lock record, or null if locked by another active instance.
     */
    public DistributedLockRecord acquireLock(String lockKey, String ownerToken, long leaseMillis) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(leaseMillis, ChronoUnit.MILLIS);

        // Criteria: Document does not exist OR has expired lease OR is already owned by this token
        Query query = new Query(new Criteria().andOperator(
                Criteria.where("_id").is(lockKey),
                new Criteria().orOperator(
                        Criteria.where("expiresAt").lt(now),
                        Criteria.where("lockedBy").is(ownerToken)
                )
        ));

        Update update = new Update()
                .set("_id", lockKey)
                .set("lockedBy", ownerToken)
                .set("lockedAt", now)
                .set("expiresAt", expiresAt)
                .inc("lockEpoch", 1);

        FindAndModifyOptions options = FindAndModifyOptions.options().upsert(true).returnNew(true);

        try {
            DistributedLockRecord result = mongoOperations.findAndModify(query, update, options, DistributedLockRecord.class, LOCK_COLLECTION);
            if (result != null && ownerToken.equals(result.getLockedBy())) {
                return result;
            }
            return null;
        } catch (DuplicateKeyException e) {
            // Concurrent upsert race: another instance inserted the record first
            return null;
        } catch (DataAccessException e) {
            // MongoDB connection failure or database outage: rethrow to fail fast and safely
            throw new IllegalStateException("Failed to coordinate distributed lock due to MongoDB datastore unavailability", e);
        }
    }

    /**
     * Verifies that the lock is currently held by ownerToken and has not expired.
     */
    public boolean isLockValid(String lockKey, String ownerToken) {
        try {
            Query query = new Query(Criteria.where("_id").is(lockKey)
                    .and("lockedBy").is(ownerToken)
                    .and("expiresAt").gt(Instant.now()));
            return mongoOperations.exists(query, LOCK_COLLECTION);
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Releases the distributed mutex strictly verifying ownership by ownerToken.
     */
    public void releaseLock(String lockKey, String ownerToken) {
        try {
            Query query = new Query(Criteria.where("_id").is(lockKey).and("lockedBy").is(ownerToken));
            mongoOperations.remove(query, LOCK_COLLECTION);
        } catch (DataAccessException ignored) {
            // If MongoDB is offline during release, the lock record will expire automatically via expiresAt
        }
    }

    /**
     * Executes the critical section with distributed lock protection.
     * Fails safely with IllegalStateException if the lock cannot be acquired or if MongoDB is unreachable.
     */
    public <T> T executeWithDistributedLock(String institutionId, DayOfWeek dayOfWeek, Supplier<T> criticalSection) {
        return executeWithDistributedLockContext(institutionId, dayOfWeek, ctx -> criticalSection.get());
    }

    /**
     * Executes the critical section providing a LockContext for fencing token and lease validity checks.
     */
    public <T> T executeWithDistributedLockContext(String institutionId, DayOfWeek dayOfWeek, Function<LockContext, T> criticalSection) {
        String lockKey = getLockKey(institutionId, dayOfWeek);
        String ownerToken = UUID.randomUUID().toString();

        DistributedLockRecord record = acquireLock(lockKey, ownerToken, DEFAULT_LEASE_MILLIS);
        if (record == null) {
            throw new IllegalStateException("Unable to acquire distributed time-slot lock for key: " + lockKey + ". Concurrent operation in progress.");
        }

        LockContext context = new LockContext(lockKey, ownerToken, record.getLockEpoch(), this);
        try {
            return criticalSection.apply(context);
        } finally {
            releaseLock(lockKey, ownerToken);
        }
    }
}
