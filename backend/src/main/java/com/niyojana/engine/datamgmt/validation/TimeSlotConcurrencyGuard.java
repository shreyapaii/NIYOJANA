package com.niyojana.engine.datamgmt.validation;

import java.time.DayOfWeek;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Concurrency Safety Guard for Time Slot Mutations
 * 
 * Problem:
 * In a stateless web layer, two simultaneous requests creating overlapping slots
 * (e.g., Slot A: 09:00-10:30 and Slot B: 09:30-10:15) could both read existing slots
 * concurrently before either has written to MongoDB. Both would pass validation in-memory,
 * and since start times are distinct, the database unique start-time index would NOT reject them.
 * 
 * Solution:
 * This guard provides fine-grained mutual exclusion striped on (institutionId + ":" + dayOfWeek).
 * Any read-validate-save critical section for a given institutional day is executed atomically,
 * ensuring sequential validation and preventing race-condition overlaps.
 */
public class TimeSlotConcurrencyGuard {

    private final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    private String getLockKey(String institutionId, DayOfWeek dayOfWeek) {
        return (institutionId != null ? institutionId : "DEFAULT") + ":" + (dayOfWeek != null ? dayOfWeek.name() : "ALL");
    }

    /**
     * Executes the critical read-validate-write action with mutual exclusion on the (institutionId, dayOfWeek) stripe.
     */
    public <T> T executeWithLock(String institutionId, DayOfWeek dayOfWeek, Supplier<T> criticalSection) {
        String key = getLockKey(institutionId, dayOfWeek);
        ReentrantLock lock = lockMap.computeIfAbsent(key, k -> new ReentrantLock());

        lock.lock();
        try {
            return criticalSection.get();
        } finally {
            lock.unlock();
            // Prune uncontented locks to prevent memory growth
            if (!lock.hasQueuedThreads()) {
                lockMap.remove(key, lock);
            }
        }
    }
}
