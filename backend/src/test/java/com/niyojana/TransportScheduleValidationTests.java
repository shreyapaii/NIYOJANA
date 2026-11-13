package com.niyojana;

import com.niyojana.engine.datamgmt.document.TransportSchedule;
import com.niyojana.engine.datamgmt.enums.TripType;
import com.niyojana.engine.datamgmt.validation.TimeInterval;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TransportScheduleValidationTests {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private TransportSchedule createValidSchedule() {
        return new TransportSchedule(
                "inst-mit",
                "route-42",
                "bus-07",
                "driver-03",
                TripType.MORNING_PICKUP,
                "07:30",
                "08:45",
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
        );
    }

    @Test
    @DisplayName("Verify valid transport schedule passes validation and obeys TimeInterval contract")
    void testValidTransportSchedule() {
        TransportSchedule schedule = createValidSchedule();

        // 1. Verify Jakarta validation passes
        Set<ConstraintViolation<TransportSchedule>> violations = validator.validate(schedule);
        assertTrue(violations.isEmpty(), "Valid TransportSchedule should produce zero violations");

        // 2. Verify TimeInterval contract mapping
        assertTrue(schedule instanceof TimeInterval, "TransportSchedule must implement TimeInterval");
        assertEquals("07:30", schedule.getStartTime(), "getStartTime() must map to departureTime");
        assertEquals("08:45", schedule.getEndTime(), "getEndTime() must map to expectedArrivalTime");
    }

    @Test
    @DisplayName("Verify inverted time range (departureTime > expectedArrivalTime) fails @ValidTimeRange")
    void testInvertedDepartureAndArrivalTime() {
        TransportSchedule schedule = createValidSchedule();
        schedule.setDepartureTime("09:00");
        schedule.setExpectedArrivalTime("08:30");

        Set<ConstraintViolation<TransportSchedule>> violations = validator.validate(schedule);
        assertFalse(violations.isEmpty(), "Inverted time range must trigger validation violation");
        boolean hasTimeRangeViolation = violations.stream()
                .anyMatch(v -> v.getMessage().contains("chronologically before endTime"));
        assertTrue(hasTimeRangeViolation, "Must fail with chronological order message");
    }

    @Test
    @DisplayName("Verify identical departure and arrival times fail @ValidTimeRange")
    void testIdenticalDepartureAndArrivalTime() {
        TransportSchedule schedule = createValidSchedule();
        schedule.setDepartureTime("08:00");
        schedule.setExpectedArrivalTime("08:00");

        Set<ConstraintViolation<TransportSchedule>> violations = validator.validate(schedule);
        assertFalse(violations.isEmpty(), "Equal departure and arrival times must fail @ValidTimeRange");
        boolean hasTimeRangeViolation = violations.stream()
                .anyMatch(v -> v.getMessage().contains("chronologically before endTime"));
        assertTrue(hasTimeRangeViolation, "Must fail with chronological order message");
    }

    @Test
    @DisplayName("Verify invalid 24-hr time formats fail @Pattern regex")
    void testInvalidTimeFormats() {
        TransportSchedule invalidHour = createValidSchedule();
        invalidHour.setDepartureTime("25:00");

        Set<ConstraintViolation<TransportSchedule>> violations1 = validator.validate(invalidHour);
        assertFalse(violations1.isEmpty(), "Hour '25:00' must violate 24-hr format pattern");

        TransportSchedule invalidMinute = createValidSchedule();
        invalidMinute.setExpectedArrivalTime("08:65");

        Set<ConstraintViolation<TransportSchedule>> violations2 = validator.validate(invalidMinute);
        assertFalse(violations2.isEmpty(), "Minute '08:65' must violate 24-hr format pattern");

        TransportSchedule garbageString = createValidSchedule();
        garbageString.setDepartureTime("invalid-time");

        Set<ConstraintViolation<TransportSchedule>> violations3 = validator.validate(garbageString);
        assertFalse(violations3.isEmpty(), "Arbitrary string must violate 24-hr format pattern");
    }

    @Test
    @DisplayName("Verify empty operating days set fails @NotEmpty constraint")
    void testEmptyOperatingDays() {
        TransportSchedule schedule = createValidSchedule();
        schedule.setOperatingDays(Collections.emptySet());

        Set<ConstraintViolation<TransportSchedule>> violations = validator.validate(schedule);
        assertFalse(violations.isEmpty(), "Empty operating days must fail @NotEmpty");
        boolean hasEmptyDaysViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("operatingDays"));
        assertTrue(hasEmptyDaysViolation, "Validation violation must be on operatingDays property");
    }
}
