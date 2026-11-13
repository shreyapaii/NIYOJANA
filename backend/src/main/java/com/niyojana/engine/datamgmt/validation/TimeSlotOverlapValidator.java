package com.niyojana.engine.datamgmt.validation;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Validates that time-slot intervals do not overlap.
 * 
 * Note: A unique index on startTime alone DOES NOT prevent interval overlaps
 * (e.g., Slot 1: 09:00-10:30 collides with Slot 2: 09:30-10:15).
 * 
 * Overlap Invariant: Two slots A and B overlap if and only if:
 *     startA < endB AND startB < endA
 */
public final class TimeSlotOverlapValidator {

    private TimeSlotOverlapValidator() {
    }

    /**
     * Evaluates whether two HH:mm intervals overlap chronologically
     */
    public static boolean doIntervalsOverlap(String startStrA, String endStrA, String startStrB, String endStrB) {
        if (startStrA == null || endStrA == null || startStrB == null || endStrB == null) {
            return false;
        }

        try {
            LocalTime startA = LocalTime.parse(startStrA);
            LocalTime endA = LocalTime.parse(endStrA);
            LocalTime startB = LocalTime.parse(startStrB);
            LocalTime endB = LocalTime.parse(endStrB);

            return startA.isBefore(endB) && startB.isBefore(endA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time format; expected HH:mm", e);
        }
    }

    /**
     * Checks a candidate interval against a list of existing intervals for collisions
     * 
     * @param candidate Candidate interval to check
     * @param existingIntervals Existing intervals on the same day/resource
     * @param excludeId Optional ID to exclude (e.g., when updating an existing record)
     * @return true if collision detected; false if safe
     */
    public static <T extends TimeInterval> boolean hasCollision(TimeInterval candidate, List<T> existingIntervals, String candidateId, java.util.function.Function<T, String> idExtractor) {
        if (candidate == null || existingIntervals == null || existingIntervals.isEmpty()) {
            return false;
        }

        for (T existing : existingIntervals) {
            if (candidateId != null && idExtractor != null) {
                String existingId = idExtractor.apply(existing);
                if (candidateId.equals(existingId)) {
                    continue; // Skip self when updating
                }
            }

            if (doIntervalsOverlap(candidate.getStartTime(), candidate.getEndTime(), existing.getStartTime(), existing.getEndTime())) {
                return true;
            }
        }

        return false;
    }
}
