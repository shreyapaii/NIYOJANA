package com.niyojana;

import com.niyojana.engine.datamgmt.document.ConstraintAuditLog;
import com.niyojana.engine.datamgmt.document.ConstraintEntity;
import com.niyojana.engine.datamgmt.embedded.*;
import com.niyojana.engine.datamgmt.enums.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConstraintSnapshotAndAuditTests {

    @Test
    @DisplayName("Verify constraint versioning: modifications increment version deterministically")
    void testConstraintVersionIncrement() {
        Map<String, Object> params = new HashMap<>();
        params.put("dayOfWeek", "MONDAY");
        params.put("periodIndices", List.of(1, 2));

        ConstraintEntity constraint = new ConstraintEntity("inst-1", ConstraintType.TEACHER_UNAVAILABLE,
                true, TargetEntityType.TEACHER, "t-sharma", params);
        constraint.setId("c-101");

        assertEquals(1, constraint.getVersion(), "Initial version must be 1");
        assertEquals(ConstraintStatus.PROPOSED, constraint.getStatus());

        // Simulate admin confirmation
        constraint.setStatus(ConstraintStatus.CONFIRMED);
        constraint.setReviewedBy("admin-1");
        constraint.setReviewedAt(Instant.now());

        // Simulate admin modifying parameters
        Map<String, Object> updatedParams = new HashMap<>();
        updatedParams.put("dayOfWeek", "MONDAY");
        updatedParams.put("periodIndices", List.of(1, 2, 3)); // Extended unavailability

        constraint.updateParameters(updatedParams, "admin-1");

        assertEquals(2, constraint.getVersion(), "Version must increment to 2 on update");
        assertEquals(List.of(1, 2, 3), constraint.getParameters().get("periodIndices"));
    }

    @Test
    @DisplayName("Verify constraint audit log records state transitions with version numbers")
    void testConstraintAuditLogCreation() {
        Map<String, Object> oldState = Map.of("dayOfWeek", "MONDAY", "periodIndices", List.of(1, 2));
        Map<String, Object> newState = Map.of("dayOfWeek", "MONDAY", "periodIndices", List.of(1, 2, 3));

        ConstraintAuditLog auditLog = new ConstraintAuditLog(
                "inst-1", "c-101", ConstraintAuditAction.MODIFIED,
                1, 2, oldState, newState, "admin-1", "Faculty requested extended leave"
        );

        assertNotNull(auditLog.getTimestamp());
        assertEquals("inst-1", auditLog.getInstitutionId());
        assertEquals("c-101", auditLog.getConstraintId());
        assertEquals(1, auditLog.getVersionBefore());
        assertEquals(2, auditLog.getVersionAfter());
        assertEquals("Faculty requested extended leave", auditLog.getReason());
    }

    @Test
    @DisplayName("Verify scheduling job constraint snapshot is immutable and isolated from live changes")
    void testConstraintSnapshotImmutability() {
        ConstraintSnapshotItem item1 = new ConstraintSnapshotItem("c-101", 1,
                ConstraintType.TEACHER_UNAVAILABLE, true, TargetEntityType.TEACHER, "t-sharma",
                Map.of("dayOfWeek", "MONDAY", "period", 1));

        ConstraintSnapshotItem item2 = new ConstraintSnapshotItem("c-102", 1,
                ConstraintType.ROOM_CAPACITY, true, TargetEntityType.CLASSROOM, "room-lh1",
                Map.of("minCapacity", 60));

        ConstraintSnapshot snapshot = new ConstraintSnapshot(Instant.now(), List.of(item1, item2));

        assertEquals(2, snapshot.getTotalRulesCount());
        assertEquals(2, snapshot.getItems().size());

        // Verify unmodifiable list protection
        assertThrows(UnsupportedOperationException.class, () -> {
            snapshot.getItems().add(new ConstraintSnapshotItem());
        }, "Snapshot items list must be strictly unmodifiable");
    }

    @Test
    @DisplayName("Verify structured scheduling diagnostics correctly matches entity types and diagnostic categories")
    void testStructuredSchedulingDiagnosticsSchema() {
        SchedulingDiagnostics diagnostics = new SchedulingDiagnostics();
        diagnostics.setFailureCategory(FailureCategory.DOMAIN_WIPEOUT);
        diagnostics.setSummary("Unable to place final period for CSE-5A due to conflicting teacher constraints.");
        diagnostics.setExecutionDurationMs(1420);

        // Category 1: Confirmed Conflict
        ConfirmedConflict conflict = new ConfirmedConflict(
                "PREASSIGNED_COLLISION", "CLASSROOM", "room-lab-2", "MONDAY_PERIOD_2",
                "Room Lab-2 pre-assigned to both CSE-5A and CSE-5B simultaneously."
        );
        diagnostics.setConfirmedConflicts(List.of(conflict));

        // Category 2: Unsatisfied Requirement
        UnsatisfiedRequirement requirement = new UnsatisfiedRequirement(
                "class-cse-5a", "CSE-5A", "sub-cs501", "CS501", 4, 3, 1
        );
        diagnostics.setUnsatisfiedRequirements(List.of(requirement));

        // Category 3: Suspected Contributing Constraint (Correct entity correspondence)
        SuspectedContributingConstraint suspected = new SuspectedContributingConstraint(
                "c-101", 2, ConstraintType.TEACHER_UNAVAILABLE,
                TargetEntityType.TEACHER, "Dr. Sharma", 4,
                "Pruned 4 candidate Monday periods P1-P4 where Classroom 201 was open."
        );
        diagnostics.setSuspectedContributingConstraints(List.of(suspected));

        // Category 4: Search Budget Metrics
        SearchBudgetMetrics metrics = new SearchBudgetMetrics(12500, 32, 60000, false);
        diagnostics.setSearchMetrics(metrics);

        // Assertions
        assertEquals(FailureCategory.DOMAIN_WIPEOUT, diagnostics.getFailureCategory());
        assertEquals(1, diagnostics.getConfirmedConflicts().size());
        assertEquals("CLASSROOM", diagnostics.getConfirmedConflicts().get(0).getEntityType());
        assertEquals(1, diagnostics.getUnsatisfiedRequirements().size());
        assertEquals(1, diagnostics.getUnsatisfiedRequirements().get(0).getUnassignedPeriodsCount());
        assertEquals(1, diagnostics.getSuspectedContributingConstraints().size());
        assertEquals(TargetEntityType.TEACHER, diagnostics.getSuspectedContributingConstraints().get(0).getTargetEntity());
        assertEquals("Dr. Sharma", diagnostics.getSuspectedContributingConstraints().get(0).getTargetName());
        assertFalse(diagnostics.getSuspectedContributingConstraints().get(0).isSoleCause());
        assertFalse(diagnostics.getSearchMetrics().isSearchBudgetExhausted());
    }
}
