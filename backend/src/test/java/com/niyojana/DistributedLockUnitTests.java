package com.niyojana;

import com.niyojana.engine.datamgmt.validation.TimeSlotDistributedLockService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Proxy;
import java.time.DayOfWeek;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

class DistributedLockUnitTests {

    @Test
    @DisplayName("Unit Test: Concurrent upsert collision (DuplicateKeyException) fails safely without executing critical section")
    void testConcurrentAcquisitionFailsOnDuplicateKey() {
        MongoOperations mockOperations = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> {
                    if ("findAndModify".equals(method.getName())) {
                        throw new DuplicateKeyException("E11000 duplicate key error collection");
                    }
                    return null;
                }
        );

        TimeSlotDistributedLockService lockService = new TimeSlotDistributedLockService(mockOperations);
        AtomicBoolean criticalSectionExecuted = new AtomicBoolean(false);

        IllegalStateException ex = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () ->
                lockService.executeWithDistributedLock("inst-1", DayOfWeek.MONDAY, () -> {
                    criticalSectionExecuted.set(true);
                    return "should-not-run";
                })
        );

        org.junit.jupiter.api.Assertions.assertFalse(criticalSectionExecuted.get(), "Critical section must NOT execute on lock acquisition failure");
        org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("Concurrent operation in progress"));
    }

    @Test
    @DisplayName("Unit Test: Datastore outage during lock acquisition fails safely with descriptive exception")
    void testDatabaseOutageFailsSafely() {
        MongoOperations mockOperations = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> {
                    if ("findAndModify".equals(method.getName())) {
                        throw new DataAccessResourceFailureException("Connection to MongoDB refused");
                    }
                    return null;
                }
        );

        TimeSlotDistributedLockService lockService = new TimeSlotDistributedLockService(mockOperations);
        AtomicBoolean criticalSectionExecuted = new AtomicBoolean(false);

        IllegalStateException ex = org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, () ->
                lockService.executeWithDistributedLock("inst-1", DayOfWeek.MONDAY, () -> {
                    criticalSectionExecuted.set(true);
                    return "should-not-run";
                })
        );

        org.junit.jupiter.api.Assertions.assertFalse(criticalSectionExecuted.get(), "Critical section must NOT execute when MongoDB is unreachable");
        org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("MongoDB datastore unavailability"));
    }

    @Test
    @DisplayName("Unit Test: Lock release strictly verifies ownerToken to prevent deleting another instance's lock")
    void testOwnershipVerificationOnRelease() {
        AtomicReference<Query> capturedQuery = new AtomicReference<>();

        MongoOperations mockOperations = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> {
                    if ("remove".equals(method.getName()) && args.length >= 1 && args[0] instanceof Query) {
                        capturedQuery.set((Query) args[0]);
                        return null;
                    }
                    return null;
                }
        );

        TimeSlotDistributedLockService lockService = new TimeSlotDistributedLockService(mockOperations);

        String lockKey = "inst-1:MONDAY";
        String ownerToken = "instance-A-uuid";

        lockService.releaseLock(lockKey, ownerToken);

        Query executedQuery = capturedQuery.get();
        org.junit.jupiter.api.Assertions.assertNotNull(executedQuery, "remove() must be invoked with a Query");
        String queryString = executedQuery.getQueryObject().toJson();

        org.junit.jupiter.api.Assertions.assertTrue(queryString.contains("\"_id\": \"inst-1:MONDAY\""), "Query must filter by target lock _id");
        org.junit.jupiter.api.Assertions.assertTrue(queryString.contains("\"lockedBy\": \"instance-A-uuid\""), "Query must filter strictly by ownerToken");
    }

    @Test
    @DisplayName("Unit Test: Fencing token and pre-persistence lease validation detects expired lease")
    void testFencingAndLeaseExpirationDetection() {
        String lockKey = "inst-1:MONDAY";
        AtomicReference<String> generatedToken = new AtomicReference<>();

        MongoOperations mockOperations = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> {
                    if ("findAndModify".equals(method.getName())) {
                        org.springframework.data.mongodb.core.query.Update update = (org.springframework.data.mongodb.core.query.Update) args[1];
                        // Extract lockedBy value from update object
                        org.bson.Document updateDoc = update.getUpdateObject();
                        org.bson.Document setDoc = (org.bson.Document) updateDoc.get("$set");
                        String token = (String) setDoc.get("lockedBy");
                        generatedToken.set(token);

                        return new TimeSlotDistributedLockService.DistributedLockRecord(
                                lockKey, token, Instant.now(), Instant.now().plusSeconds(5), 42L);
                    }
                    if ("exists".equals(method.getName())) {
                        // Simulate lease expired or stolen by another instance
                        return false;
                    }
                    return null;
                }
        );

        TimeSlotDistributedLockService lockService = new TimeSlotDistributedLockService(mockOperations);
        AtomicBoolean detectedInvalidLease = new AtomicBoolean(false);

        lockService.executeWithDistributedLockContext("inst-1", DayOfWeek.MONDAY, ctx -> {
            org.junit.jupiter.api.Assertions.assertEquals(42L, ctx.getLockEpoch(), "Context must expose fencing epoch");
            if (!ctx.isStillValid()) {
                detectedInvalidLease.set(true);
                return "lease-expired";
            }
            return "committed";
        });

        org.junit.jupiter.api.Assertions.assertTrue(detectedInvalidLease.get(), "Critical section must detect that lease expired before committing writes");
    }

    @Test
    @DisplayName("Unit Test: Successful lock acquisition, execution, and automatic release")
    void testSuccessfulAcquisitionAndRelease() {
        String lockKey = "inst-1:MONDAY";
        AtomicBoolean releaseCalled = new AtomicBoolean(false);

        MongoOperations mockOperations = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> {
                    if ("findAndModify".equals(method.getName())) {
                        org.springframework.data.mongodb.core.query.Update update = (org.springframework.data.mongodb.core.query.Update) args[1];
                        org.bson.Document setDoc = (org.bson.Document) update.getUpdateObject().get("$set");
                        String token = (String) setDoc.get("lockedBy");
                        return new TimeSlotDistributedLockService.DistributedLockRecord(
                                lockKey, token, Instant.now(), Instant.now().plusSeconds(5), 1L);
                    }
                    if ("remove".equals(method.getName())) {
                        releaseCalled.set(true);
                        return null;
                    }
                    return null;
                }
        );

        TimeSlotDistributedLockService lockService = new TimeSlotDistributedLockService(mockOperations);

        String result = lockService.executeWithDistributedLock("inst-1", DayOfWeek.MONDAY, () -> "success-payload");

        org.junit.jupiter.api.Assertions.assertEquals("success-payload", result);
        org.junit.jupiter.api.Assertions.assertTrue(releaseCalled.get(), "Release must be invoked upon critical section exit");
    }
}
