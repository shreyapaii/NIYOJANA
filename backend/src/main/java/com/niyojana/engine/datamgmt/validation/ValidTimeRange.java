package com.niyojana.engine.datamgmt.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validates that startTime is strictly before endTime (24-hour HH:mm ordering)
 */
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TimeRangeValidator.class)
@Documented
public @interface ValidTimeRange {
    String message() default "startTime must be chronologically before endTime";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
