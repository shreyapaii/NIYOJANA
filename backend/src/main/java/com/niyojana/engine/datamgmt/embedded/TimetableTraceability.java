package com.niyojana.engine.datamgmt.embedded;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Audit traceability metadata linking a published Timetable to the exact job and constraint versions
 */
public class TimetableTraceability {

    private Instant jobStartedAt;
    private Instant jobCompletedAt;
    private long solverDurationMs;
    private int evaluatedConstraintCount;
    private List<Map<String, Object>> constraintRuleRevisions = new ArrayList<>();

    public TimetableTraceability() {
    }

    public TimetableTraceability(Instant jobStartedAt, Instant jobCompletedAt, long solverDurationMs,
                                 int evaluatedConstraintCount, List<Map<String, Object>> constraintRuleRevisions) {
        this.jobStartedAt = jobStartedAt;
        this.jobCompletedAt = jobCompletedAt;
        this.solverDurationMs = solverDurationMs;
        this.evaluatedConstraintCount = evaluatedConstraintCount;
        this.constraintRuleRevisions = constraintRuleRevisions != null ? constraintRuleRevisions : new ArrayList<>();
    }

    public Instant getJobStartedAt() {
        return jobStartedAt;
    }

    public void setJobStartedAt(Instant jobStartedAt) {
        this.jobStartedAt = jobStartedAt;
    }

    public Instant getJobCompletedAt() {
        return jobCompletedAt;
    }

    public void setJobCompletedAt(Instant jobCompletedAt) {
        this.jobCompletedAt = jobCompletedAt;
    }

    public long getSolverDurationMs() {
        return solverDurationMs;
    }

    public void setSolverDurationMs(long solverDurationMs) {
        this.solverDurationMs = solverDurationMs;
    }

    public int getEvaluatedConstraintCount() {
        return evaluatedConstraintCount;
    }

    public void setEvaluatedConstraintCount(int evaluatedConstraintCount) {
        this.evaluatedConstraintCount = evaluatedConstraintCount;
    }

    public List<Map<String, Object>> getConstraintRuleRevisions() {
        return constraintRuleRevisions;
    }

    public void setConstraintRuleRevisions(List<Map<String, Object>> constraintRuleRevisions) {
        this.constraintRuleRevisions = constraintRuleRevisions;
    }
}
