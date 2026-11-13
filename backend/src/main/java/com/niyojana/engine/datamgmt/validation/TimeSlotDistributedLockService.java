package com.niyojana.engine.datamgmt.validation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Cross-Instance Distributed Mutex for Time Slot Mutations (MongoDB-Backed)
 * 
 * Architectural Role:
 * Solves the horizontal scaling limitation of JVM-level synchronization (TimeSlotConcurrencyGuard).
 * When multiple backend instances run behind a load balancer, local locks cannot coordinate.
 * 
 * Mechanism:
 * Uses atomic MongoDB {@code findAndModify} on the {@code time_slot_distributed_locks} collection.
 * 1. Attempts to acquire an exclusive lease for {@code institutionId:dayOfWeek}.
 * 2. An unexpired lock held by another instance/thread prevents acquisition.
 * 3. Expired locks (older than lease duration) are automatically overridden to prevent deadlocks
 *    if an instance crashes while holding the lock.
 * 4. Critical section executes only when the lock is acquired.
 * 5. Explicit lock release deletes or resets the lock record upon completion.
 * 
 * Verification Status:
 * This component is structured and integrated into Spring context.
 * Live distributed lock execution requires a running MongoDB cluster and is categorized
 * as UNVERIFIED on live instances until a MongoDB daemon is active.
 */
@Service
public class TimeSlotDistributedLockService {

    public static final String LOCK_COLLECTION = "time_slot_distributed_locks";
    private static final long DEFAULT_LEASE_MILLIS = 5000; // 5 seconds safety timeout

    private final MongoTemplate mongoTemplate;

    @Autowired
    public TimeSlotDistributedLockService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Document(collection = LOCK_COLLECTION)
    public static class DistributedLockRecord {
        @Id
        private String id;
        private String lockedBy;
        private Instant lockedAt;
        private Instant expiresAt;

        public DistributedLockRecord() {}

        public DistributedLockRecord(String id, String lockedBy, Instant lockedAt, Instant expiresAt) {
            this.id = id;
            this.lockedBy = lockedBy;
            this.lockedAt = lockedAt;
            this.expiresAt = expiresAt;
        }

        public String getId() { return id; }
        public String getLockedBy() { return lockedBy; }
        public Instant getLockedAt() { return lockedAt; }
        public Instant getExpiresAt() { return expiresAt; }
    }

    private String getLockKey(String institutionId, DayOfWeek dayOfWeek) {
        return (institutionId != null ? institutionId : "DEFAULT") + ":" + (dayOfWeek != null ? dayOfWeek.name() : "ALL");
    }

    /**
     * Attempts atomic acquisition of the distributed mutex for the institution and day.
     */
    public boolean acquireLock(String lockKey, String ownerToken, long leaseMillis) {
        try {
            Instant now = Instant.now();
            Instant expiresAt = now.plus(leaseMillis, ChronoUnit.MILLIS);

            // Criteria: Lock document does not exist OR is expired OR already owned by this token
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
                    .set("expiresAt", expiresAt);

            FindAndModifyOptions options = FindAndModifyOptions.options().upsert(true).returnNew(true);

            DistributedLockRecord result = mongoTemplate.findAndModify(query, update, options, DistributedLockRecord.class, LOCK_COLLECTION);
            return result != null && ownerToken.equals(result.getLockedBy());
        } catch (DataAccessException e) {
            // E.g., DuplicateKeyException when another instance raced and inserted the record first
            return false;
        }
    }

    /**
     * Releases the distributed mutex if currently owned by the given token.
     */
    public void releaseLock(String lockKey, String ownerToken) {
        try {
            Query query = new Query(Criteria.where("_id").is(lockKey).and("lockedBy").is(ownerToken));
            mongoTemplate.remove(query, LOCK_COLLECTION);
        } catch (DataAccessException ignored) {
            // MongoDB disconnected or lock already expired/removed
        }
    }

    /**
     * Executes the supplier with distributed coordination across instances.
     * Throws IllegalStateException if the lock cannot be acquired due to concurrent activity.
     */
    public <T> T executeWithDistributedLock(String institutionId, DayOfWeek dayOfWeek, Supplier<T> criticalSection) {
        String lockKey = getLockKey(institutionId, dayOfWeek);
        String ownerToken = UUID.randomUUID().toString();

        boolean acquired = acquireLock(lockKey, ownerToken, DEFAULT_LEASE_MILLIS);
        if (!acquired) {
            throw new IllegalStateException("Unable to acquire distributed time-slot lock for key: " + lockKey + ". Concurrent operation in progress.");
        }

        try {
            return criticalSection.get();
        } finally {
            releaseLock(lockKey, ownerToken);
        }
    }
}
