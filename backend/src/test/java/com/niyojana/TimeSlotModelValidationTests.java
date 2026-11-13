package com.niyojana;

import com.niyojana.engine.datamgmt.document.TimeSlot;
import com.niyojana.engine.datamgmt.enums.SlotType;
import com.niyojana.engine.datamgmt.validation.TimeSlotOverlapValidator;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotModelValidationTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Verify valid academic period configuration (periodIndex in 1..8)")
    void testValidAcademicPeriod() {
        TimeSlot p1 = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 1, "09:00", "09:55");
        TimeSlot p8 = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 8, "16:40", "17:35");

        assertTrue(validator.validate(p1).isEmpty());
        assertTrue(validator.validate(p8).isEmpty());
        assertFalse(p1.isBreak());
        assertEquals(SlotType.ACADEMIC_PERIOD, p1.getSlotType());
    }

    @Test
    @DisplayName("Verify academic period rejects invalid periodIndex (0 or > 8)")
    void testInvalidAcademicPeriodIndices() {
        TimeSlot p0 = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 0, "08:00", "08:55");
        TimeSlot p9 = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 9, "17:40", "18:35");

        assertFalse(validator.validate(p0).isEmpty(), "Period 0 should violate validation constraint");
        assertFalse(validator.validate(p9).isEmpty(), "Period 9 should violate validation constraint (max 8)");
    }

    @Test
    @DisplayName("Verify break period configuration (periodIndex == null, isBreak == true)")
    void testBreakPeriodConfiguration() {
        TimeSlot lunch = TimeSlot.createBreakSlot("inst-1", DayOfWeek.MONDAY, "LUNCH_BREAK", "12:55", "13:45");

        assertTrue(validator.validate(lunch).isEmpty(), "Valid break slot should pass validation");
        assertNull(lunch.getPeriodIndex(), "Break slot must have null periodIndex");
        assertTrue(lunch.isBreak(), "Break slot must have isBreak=true");
        assertEquals(SlotType.BREAK_PERIOD, lunch.getSlotType());
        assertEquals("LUNCH_BREAK", lunch.getBreakTitle());
    }

    @Test
    @DisplayName("Verify interval overlap validation detects conflicting time spans")
    void testIntervalOverlapDetection() {
        // Interval A: 09:00 to 10:30
        // Interval B: 09:30 to 10:15 (Completely inside A) -> Overlap!
        assertTrue(TimeSlotOverlapValidator.doIntervalsOverlap("09:00", "10:30", "09:30", "10:15"));

        // Interval A: 09:00 to 10:00
        // Interval B: 09:45 to 10:45 (Partial overlap) -> Overlap!
        assertTrue(TimeSlotOverlapValidator.doIntervalsOverlap("09:00", "10:00", "09:45", "10:45"));

        // Interval A: 09:00 to 09:55
        // Interval B: 09:55 to 10:50 (Abutting / Consecutive - Not overlapping!)
        assertFalse(TimeSlotOverlapValidator.doIntervalsOverlap("09:00", "09:55", "09:55", "10:50"),
                "Consecutive slots that share boundary (09:55) must NOT be considered overlapping");

        // Interval A: 09:00 to 09:55
        // Interval B: 11:00 to 11:55 (Disjoint)
        assertFalse(TimeSlotOverlapValidator.doIntervalsOverlap("09:00", "09:55", "11:00", "11:55"));
    }

    @Test
    @DisplayName("Verify collision check over a list of existing time slots")
    void testCollisionCheckOverList() {
        TimeSlot slot1 = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 1, "09:00", "09:55");
        slot1.setId("slot-1");
        TimeSlot slot2 = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 2, "09:55", "10:50");
        slot2.setId("slot-2");

        List<TimeSlot> existing = List.of(slot1, slot2);

        // Candidate overlapping slot1: 09:30 to 10:20
        TimeSlot conflictingCandidate = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 3, "09:30", "10:20");
        boolean hasConflict = TimeSlotOverlapValidator.hasCollision(conflictingCandidate, existing, null, TimeSlot::getId);
        assertTrue(hasConflict, "Should detect overlap with existing slots");

        // Candidate non-overlapping: 11:00 to 11:55
        TimeSlot safeCandidate = TimeSlot.createAcademicPeriod("inst-1", DayOfWeek.MONDAY, 3, "11:00", "11:55");
        boolean safeConflict = TimeSlotOverlapValidator.hasCollision(safeCandidate, existing, null, TimeSlot::getId);
        assertFalse(safeConflict, "Should report safe for disjoint slot");
    }
}
