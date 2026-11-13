package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.embedded.ConstraintSnapshot;
import com.niyojana.engine.datamgmt.embedded.SchedulingDiagnostics;
import com.niyojana.engine.datamgmt.enums.JobState;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Scheduling Execution Job (Engine 3)
 * Tracks execution states, immutable constraint snapshots, and structured diagnostics.
 */
@Document(collection = "scheduling_jobs")
@CompoundIndexes({
        @CompoundIndex(name = "inst_job_status_idx", def = "{'institutionId': 1, 'status': 1}"),
        @CompoundIndex(name = "inst_job_started_idx", def = "{'institutionId': 1, 'startedAt': -1}")
})
public class SchedulingJob {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "academicYear is mandatory")
    private String academicYear;

    @Min(value = 1, message = "semester must be at least 1")
    private int semester;

    @NotBlank(message = "department is mandatory")
    private String department;

    @NotNull(message = "status is mandatory")
    private JobState status = JobState.QUEUED;

    private ConstraintSnapshot constraintSnapshot;

    private String candidateTimetableId;

    private SchedulingDiagnostics diagnostics = new SchedulingDiagnostics();

    @CreatedDate
    private Instant queuedAt = Instant.now();

    private Instant startedAt;

    private Instant completedAt;

    private long executionDurationMs;

    public SchedulingJob() {
    }

    public SchedulingJob(String institutionId, String academicYear, int semester, String department, ConstraintSnapshot constraintSnapshot) {
        this.institutionId = institutionId;
        this.academicYear = academicYear;
        this.semester = semester;
        this.department = department;
        this.constraintSnapshot = constraintSnapshot;
        this.status = JobState.QUEUED;
        this.queuedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(String institutionId) {
        this.institutionId = institutionId;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public JobState getStatus() {
        return status;
    }

    public void setStatus(JobState status) {
        this.status = status;
    }

    public ConstraintSnapshot getConstraintSnapshot() {
        return constraintSnapshot;
    }

    public void setConstraintSnapshot(ConstraintSnapshot constraintSnapshot) {
        this.constraintSnapshot = constraintSnapshot;
    }

    public String getCandidateTimetableId() {
        return candidateTimetableId;
    }

    public void setCandidateTimetableId(String candidateTimetableId) {
        this.candidateTimetableId = candidateTimetableId;
    }

    public SchedulingDiagnostics getDiagnostics() {
        return diagnostics;
    }

    public void setDiagnostics(SchedulingDiagnostics diagnostics) {
        this.diagnostics = diagnostics != null ? diagnostics : new SchedulingDiagnostics();
    }

    public Instant getQueuedAt() {
        return queuedAt;
    }

    public void setQueuedAt(Instant queuedAt) {
        this.queuedAt = queuedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public long getExecutionDurationMs() {
        return executionDurationMs;
    }

    public void setExecutionDurationMs(long executionDurationMs) {
        this.executionDurationMs = executionDurationMs;
    }
}
