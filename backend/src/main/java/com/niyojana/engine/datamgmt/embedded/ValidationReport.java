package com.niyojana.engine.datamgmt.embedded;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Audit gate report produced by the Independent Post-Generation Schedule Validator
 */
public class ValidationReport {

    private boolean passed;
    private Instant validatedAt;
    private int evaluatedSlotsCount;
    private int totalViolationsCount;
    private List<ValidationConflict> conflicts = new ArrayList<>();

    public ValidationReport() {
        this.validatedAt = Instant.now();
    }

    public ValidationReport(boolean passed, int evaluatedSlotsCount, List<ValidationConflict> conflicts) {
        this.passed = passed;
        this.validatedAt = Instant.now();
        this.evaluatedSlotsCount = evaluatedSlotsCount;
        this.conflicts = conflicts != null ? conflicts : new ArrayList<>();
        this.totalViolationsCount = this.conflicts.size();
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public Instant getValidatedAt() {
        return validatedAt;
    }

    public void setValidatedAt(Instant validatedAt) {
        this.validatedAt = validatedAt;
    }

    public int getEvaluatedSlotsCount() {
        return evaluatedSlotsCount;
    }

    public void setEvaluatedSlotsCount(int evaluatedSlotsCount) {
        this.evaluatedSlotsCount = evaluatedSlotsCount;
    }

    public int getTotalViolationsCount() {
        return totalViolationsCount;
    }

    public void setTotalViolationsCount(int totalViolationsCount) {
        this.totalViolationsCount = totalViolationsCount;
    }

    public List<ValidationConflict> getConflicts() {
        return conflicts;
    }

    public void setConflicts(List<ValidationConflict> conflicts) {
        this.conflicts = conflicts != null ? conflicts : new ArrayList<>();
        this.totalViolationsCount = this.conflicts.size();
    }
}
