package com.niyojana.engine.datamgmt.embedded;

import com.niyojana.engine.datamgmt.enums.FailureCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * Structured diagnostic schema in SchedulingJob capturing failures across all 4 scientific categories
 */
public class SchedulingDiagnostics {

    private FailureCategory failureCategory = FailureCategory.NONE;
    private String summary;
    private long executionDurationMs;
    private SearchBudgetMetrics searchMetrics;
    private List<ConfirmedConflict> confirmedConflicts = new ArrayList<>();
    private List<UnsatisfiedRequirement> unsatisfiedRequirements = new ArrayList<>();
    private List<SuspectedContributingConstraint> suspectedContributingConstraints = new ArrayList<>();

    public SchedulingDiagnostics() {
    }

    public FailureCategory getFailureCategory() {
        return failureCategory;
    }

    public void setFailureCategory(FailureCategory failureCategory) {
        this.failureCategory = failureCategory;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public long getExecutionDurationMs() {
        return executionDurationMs;
    }

    public void setExecutionDurationMs(long executionDurationMs) {
        this.executionDurationMs = executionDurationMs;
    }

    public SearchBudgetMetrics getSearchMetrics() {
        return searchMetrics;
    }

    public void setSearchMetrics(SearchBudgetMetrics searchMetrics) {
        this.searchMetrics = searchMetrics;
    }

    public List<ConfirmedConflict> getConfirmedConflicts() {
        return confirmedConflicts;
    }

    public void setConfirmedConflicts(List<ConfirmedConflict> confirmedConflicts) {
        this.confirmedConflicts = confirmedConflicts != null ? confirmedConflicts : new ArrayList<>();
    }

    public List<UnsatisfiedRequirement> getUnsatisfiedRequirements() {
        return unsatisfiedRequirements;
    }

    public void setUnsatisfiedRequirements(List<UnsatisfiedRequirement> unsatisfiedRequirements) {
        this.unsatisfiedRequirements = unsatisfiedRequirements != null ? unsatisfiedRequirements : new ArrayList<>();
    }

    public List<SuspectedContributingConstraint> getSuspectedContributingConstraints() {
        return suspectedContributingConstraints;
    }

    public void setSuspectedContributingConstraints(List<SuspectedContributingConstraint> suspectedContributingConstraints) {
        this.suspectedContributingConstraints = suspectedContributingConstraints != null ? suspectedContributingConstraints : new ArrayList<>();
    }
}
