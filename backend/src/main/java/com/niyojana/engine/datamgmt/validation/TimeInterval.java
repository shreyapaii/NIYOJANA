package com.niyojana.engine.datamgmt.validation;

/**
 * Common contract for entities with a startTime and endTime in HH:mm 24-hr format
 */
public interface TimeInterval {
    String getStartTime();
    String getEndTime();
}
