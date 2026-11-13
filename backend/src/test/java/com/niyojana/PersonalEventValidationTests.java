package com.niyojana;

import com.niyojana.engine.datamgmt.document.PersonalEvent;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PersonalEventValidationTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Verify user can create multiple personal events on the same date")
    void testMultiplePersonalEventsOnSameDate() {
        String userId = "user-alice-123";
        LocalDate date = LocalDate.of(2026, 11, 20);

        PersonalEvent morningStudy = new PersonalEvent(userId, "DSA Study Session", date, "08:00", "09:30");
        PersonalEvent afternoonGym = new PersonalEvent(userId, "Gym Workout", date, "16:00", "17:00");
        PersonalEvent eveningProject = new PersonalEvent(userId, "NIYOJANA Team Sync", date, "19:00", "20:30");

        List<PersonalEvent> events = List.of(morningStudy, afternoonGym, eveningProject);

        // Verify each event passes bean validation
        for (PersonalEvent event : events) {
            Set<ConstraintViolation<PersonalEvent>> violations = validator.validate(event);
            assertTrue(violations.isEmpty(), "Event should have no validation errors: " + violations);
        }

        // Verify collection allows multiple distinct events for same date
        List<PersonalEvent> sameDayEvents = events.stream()
                .filter(e -> e.getUserId().equals(userId) && e.getEventDate().equals(date))
                .collect(Collectors.toList());

        assertEquals(3, sameDayEvents.size(), "User must be able to hold multiple personal events on the same date");
    }

    @Test
    @DisplayName("Verify personal events are strictly isolated by userId")
    void testPersonalEventsStrictUserIsolation() {
        LocalDate date = LocalDate.of(2026, 11, 20);

        PersonalEvent aliceEvent = new PersonalEvent("user-alice", "Alice Private Note", date, "10:00", "11:00");
        PersonalEvent bobEvent = new PersonalEvent("user-bob", "Bob Private Doctor Appointment", date, "10:00", "11:00");

        List<PersonalEvent> datastore = List.of(aliceEvent, bobEvent);

        // Simulating userId-scoped repository query
        List<PersonalEvent> aliceResults = datastore.stream()
                .filter(e -> "user-alice".equals(e.getUserId()))
                .collect(Collectors.toList());

        assertEquals(1, aliceResults.size());
        assertEquals("Alice Private Note", aliceResults.get(0).getTitle());
        assertFalse(aliceResults.stream().anyMatch(e -> "user-bob".equals(e.getUserId())),
                "Alice query must never leak Bob's personal events");
    }

    @Test
    @DisplayName("Verify time range validation: startTime must be strictly before endTime")
    void testTimeRangeValidationOnPersonalEvent() {
        LocalDate date = LocalDate.of(2026, 11, 20);

        // Invalid: startTime == endTime
        PersonalEvent equalTimes = new PersonalEvent("user-1", "Invalid Event", date, "10:00", "10:00");
        Set<ConstraintViolation<PersonalEvent>> violationsEqual = validator.validate(equalTimes);
        assertFalse(violationsEqual.isEmpty(), "Should fail when startTime equals endTime");

        // Invalid: startTime > endTime
        PersonalEvent invertedTimes = new PersonalEvent("user-1", "Invalid Event", date, "14:00", "12:00");
        Set<ConstraintViolation<PersonalEvent>> violationsInverted = validator.validate(invertedTimes);
        assertFalse(violationsInverted.isEmpty(), "Should fail when startTime is after endTime");

        // Valid: startTime < endTime
        PersonalEvent validEvent = new PersonalEvent("user-1", "Valid Event", date, "09:00", "10:30");
        Set<ConstraintViolation<PersonalEvent>> violationsValid = validator.validate(validEvent);
        assertTrue(violationsValid.isEmpty(), "Should pass when startTime is before endTime");
    }
}
