package com.niyojana;

import com.niyojana.engine.datamgmt.document.TimeSlot;
import com.niyojana.engine.datamgmt.validation.TimeSlotConcurrencyGuard;
import com.niyojana.engine.datamgmt.validation.TimeSlotOverlapValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotConcurrencyTests {

    @Test
    @DisplayName("Verify concurrent requests creating overlapping time-slots are safely serialized and rejected")
    void testConcurrentOverlappingSlotCreation() throws InterruptedException, ExecutionException {
        TimeSlotConcurrencyGuard guard = new TimeSlotConcurrencyGuard();
        List<TimeSlot> datastore = Collections.synchronizedList(new ArrayList<>());

        String institutionId = "inst-concurrency-test";
        DayOfWeek dayOfWeek = DayOfWeek.MONDAY;

        // Two overlapping slots with DIFFERENT start times
        // Slot A: 09:00 - 10:30
        // Slot B: 09:30 - 10:15 (Overlaps A, but starts at 09:30 so start-time index would NOT catch it)
        TimeSlot slotA = TimeSlot.createAcademicPeriod(institutionId, dayOfWeek, 1, "09:00", "10:30");
        slotA.setId("slot-A");

        TimeSlot slotB = TimeSlot.createAcademicPeriod(institutionId, dayOfWeek, 2, "09:30", "10:15");
        slotB.setId("slot-B");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger collisionCount = new AtomicInteger(0);

        Callable<Boolean> taskA = () -> {
            startLatch.await();
            return guard.executeWithLock(institutionId, dayOfWeek, () -> {
                // 1. Read existing slots for institution & day
                List<TimeSlot> existing = new ArrayList<>(datastore);
                // 2. Validate interval overlap
                if (TimeSlotOverlapValidator.hasCollision(slotA, existing, slotA.getId(), TimeSlot::getId)) {
                    collisionCount.incrementAndGet();
                    return false;
                }
                // 3. Persist
                datastore.add(slotA);
                successCount.incrementAndGet();
                return true;
            });
        };

        Callable<Boolean> taskB = () -> {
            startLatch.await();
            return guard.executeWithLock(institutionId, dayOfWeek, () -> {
                // 1. Read existing slots for institution & day
                List<TimeSlot> existing = new ArrayList<>(datastore);
                // 2. Validate interval overlap
                if (TimeSlotOverlapValidator.hasCollision(slotB, existing, slotB.getId(), TimeSlot::getId)) {
                    collisionCount.incrementAndGet();
                    return false;
                }
                // 3. Persist
                datastore.add(slotB);
                successCount.incrementAndGet();
                return true;
            });
        };

        Future<Boolean> futureA = executor.submit(taskA);
        Future<Boolean> futureB = executor.submit(taskB);

        // Release latch simultaneously to provoke race condition
        startLatch.countDown();

        boolean resultA = futureA.get();
        boolean resultB = futureB.get();

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Verification: Exactly one request must succeed, and the other must be rejected
        assertEquals(1, successCount.get(), "Exactly one slot should succeed");
        assertEquals(1, collisionCount.get(), "The overlapping concurrent request must be rejected as collision");
        assertEquals(1, datastore.size(), "Datastore must contain only the non-conflicting persisted slot");
        assertTrue(resultA ^ resultB, "One must return true and the other false (XOR)");
        assertEquals(0, guard.getActiveKeyCount(), "Active key count must return to 0 after all threads finish");
    }

    @Test
    @DisplayName("Verify lock lifecycle under multi-threaded contention cleans up map without leaving orphan or duplicate locks")
    void testLockLifecycleUnderContention() throws InterruptedException {
        TimeSlotConcurrencyGuard guard = new TimeSlotConcurrencyGuard();
        String institutionId = "inst-contention";
        DayOfWeek day = DayOfWeek.TUESDAY;

        int numThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numThreads);
        AtomicInteger executionCounter = new AtomicInteger(0);

        for (int i = 0; i < numThreads; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    guard.executeWithLock(institutionId, day, () -> {
                        executionCounter.incrementAndGet();
                        try {
                            Thread.sleep(10); // simulate brief work inside lock
                        } catch (InterruptedException ignored) {}
                        return null;
                    });
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        boolean finished = doneLatch.await(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(finished, "All threads must finish execution");
        assertEquals(numThreads, executionCounter.get(), "All 10 threads must execute their critical section");
        assertEquals(0, guard.getActiveKeyCount(), "Lock map must be completely pruned of idle entries after all threads complete");
    }
}
