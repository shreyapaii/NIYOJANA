package com.niyojana.engine.datamgmt.validation;

import java.time.DayOfWeek;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Concurrency Safety Guard for Time Slot Mutations (Single-JVM In-Memory Layer)
 * 
 * Life-Cycle Race Resolution:
 * The previous implementation checked !lock.hasQueuedThreads() and invoked lockMap.remove(key, lock),
 * which allowed a race condition: a concurrent thread could obtain a reference to the old lock right before
 * removal, while a subsequent thread would receive a newly instantiated lock, allowing two threads to execute
 * the critical section concurrently.
 * 
 * This corrected implementation uses atomic reference counting under ConcurrentHashMap#compute.
 * The lock node is incremented atomically upon entry and decremented atomically upon exit.
 * It is only evicted from the map when refCount reaches zero, ensuring that no thread can ever receive
 * a divergent lock instance for the same key.
 * 
 * Distributed Limitations:
 * JVM-level locks (ReentrantLock) operate solely within the local process heap.
 * In a multi-node cluster (horizontal scaling), separate backend instances cannot coordinate via this guard.
 * Cross-instance concurrency protection must be handled at the database level via MongoDB partial unique indexes
 * and/or distributed locks on MongoDB.
 */
public class TimeSlotConcurrencyGuard {

    private static class LockNode {
        final ReentrantLock lock = new ReentrantLock();
        int refCount = 0;
    }

    private final ConcurrentHashMap<String, LockNode> lockMap = new ConcurrentHashMap<>();

    private String getLockKey(String institutionId, DayOfWeek dayOfWeek) {
        return (institutionId != null ? institutionId : "DEFAULT") + ":" + (dayOfWeek != null ? dayOfWeek.name() : "ALL");
    }

    /**
     * Executes the critical read-validate-write action with mutual exclusion on the (institutionId, dayOfWeek) stripe.
     * Atomically coordinates lock lifecycle to prevent lock-removal race conditions.
     */
    public <T> T executeWithLock(String institutionId, DayOfWeek dayOfWeek, Supplier<T> criticalSection) {
        String key = getLockKey(institutionId, dayOfWeek);

        // 1. Atomically acquire/increment reference count for this key under map compute
        LockNode node = lockMap.compute(key, (k, existing) -> {
            if (existing == null) {
                existing = new LockNode();
            }
            existing.refCount++;
            return existing;
        });

        node.lock.lock();
        try {
            return criticalSection.get();
        } finally {
            node.lock.unlock();

            // 2. Atomically decrement and prune only when refCount reaches zero
            lockMap.compute(key, (k, existing) -> {
                if (existing != null) {
                    existing.refCount--;
                    if (existing.refCount <= 0) {
                        return null; // Signals ConcurrentHashMap to remove key atomically
                    }
                }
                return existing;
            });
        }
    }

    /**
     * Returns the number of currently active or queued lock keys in memory (for observability and testing).
     */
    public int getActiveKeyCount() {
        return lockMap.size();
    }
}
