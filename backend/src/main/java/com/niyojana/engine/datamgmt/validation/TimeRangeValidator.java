package com.niyojana.engine.datamgmt.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class TimeRangeValidator implements ConstraintValidator<ValidTimeRange, TimeInterval> {

    @Override
    public boolean isValid(TimeInterval value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        String start = value.getStartTime();
        String end = value.getEndTime();

        if (start == null || end == null) {
            return true; // Checked by @NotNull on individual fields
        }

        try {
            LocalTime startTime = LocalTime.parse(start);
            LocalTime endTime = LocalTime.parse(end);
            return startTime.isBefore(endTime);
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
