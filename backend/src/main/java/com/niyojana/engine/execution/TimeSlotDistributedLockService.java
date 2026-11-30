package com.niyojana.engine.execution;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Engine 3: Distributed Concurrency Coordination with Fencing Tokens
 * 
 * Prevents concurrent overlapping timetable generation runs for the same institution scope
 * and issues monotonically increasing fencing tokens to prevent stale writes.
 */
@Service("schedulingScopeLockService")
public class TimeSlotDistributedLockService {

    private static final Logger log = LoggerFactory.getLogger(TimeSlotDistributedLockService.class);

    private final ConcurrentHashMap<String, LockMetadata> activeLocks = new ConcurrentHashMap<>();
    private final AtomicLong fencingTokenGenerator = new AtomicLong(1000L);

    public record LockMetadata(
            String scopeKey,
            long fencingToken,
            Instant acquiredAt,
            String jobId
    ) {}

    public synchronized Long tryAcquireLock(String institutionId, String academicYear, int semester, String department, String jobId) {
        String key = institutionId + ":" + academicYear + ":" + semester + ":" + department;
        LockMetadata existing = activeLocks.get(key);

        // Auto-expire locks held longer than 5 minutes to avoid deadlocks on abnormal termination
        if (existing != null) {
            if (Instant.now().isAfter(existing.acquiredAt().plusSeconds(300))) {
                log.warn("Releasing stale lock on scope {} held by job {}", key, existing.jobId());
                activeLocks.remove(key);
            } else {
                log.info("Scope {} is currently locked by job {}", key, existing.jobId());
                return null;
            }
        }

        long token = fencingTokenGenerator.incrementAndGet();
        LockMetadata lock = new LockMetadata(key, token, Instant.now(), jobId);
        activeLocks.put(key, lock);
        log.info("Acquired scheduling lock on scope {} for job {} with fencing token {}", key, jobId, token);
        return token;
    }

    public synchronized void releaseLock(String institutionId, String academicYear, int semester, String department, String jobId) {
        String key = institutionId + ":" + academicYear + ":" + semester + ":" + department;
        LockMetadata lock = activeLocks.get(key);
        if (lock != null && lock.jobId().equals(jobId)) {
            activeLocks.remove(key);
            log.info("Released scheduling lock on scope {} for job {}", key, jobId);
        }
    }
}
