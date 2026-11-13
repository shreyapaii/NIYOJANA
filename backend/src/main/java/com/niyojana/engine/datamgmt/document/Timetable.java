package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.embedded.TimetableEntry;
import com.niyojana.engine.datamgmt.embedded.TimetableTraceability;
import com.niyojana.engine.datamgmt.embedded.ValidationReport;
import com.niyojana.engine.datamgmt.enums.TimetableStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Academic Timetable Matrix
 * Explicitly links to the generating schedulingJobId and embeds full validation/traceability audit data.
 */
@Document(collection = "timetables")
@CompoundIndexes({
        @CompoundIndex(name = "inst_academic_scope_idx", def = "{'institutionId': 1, 'academicYear': 1, 'department': 1, 'semester': 1, 'status': 1}")
})
public class Timetable {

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
    private TimetableStatus status = TimetableStatus.DRAFT;

    @NotBlank(message = "schedulingJobId is mandatory for complete algorithmic traceability")
    @Indexed
    private String schedulingJobId;

    private TimetableTraceability traceability = new TimetableTraceability();

    private List<TimetableEntry> entries = new ArrayList<>();

    private ValidationReport validationReport;

    private String publishedBy;

    private Instant publishedAt;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public Timetable() {
    }

    public Timetable(String institutionId, String academicYear, int semester, String department, String schedulingJobId) {
        this.institutionId = institutionId;
        this.academicYear = academicYear;
        this.semester = semester;
        this.department = department;
        this.schedulingJobId = schedulingJobId;
        this.status = TimetableStatus.DRAFT;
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

    public TimetableStatus getStatus() {
        return status;
    }

    public void setStatus(TimetableStatus status) {
        this.status = status;
    }

    public String getSchedulingJobId() {
        return schedulingJobId;
    }

    public void setSchedulingJobId(String schedulingJobId) {
        this.schedulingJobId = schedulingJobId;
    }

    public TimetableTraceability getTraceability() {
        return traceability;
    }

    public void setTraceability(TimetableTraceability traceability) {
        this.traceability = traceability;
    }

    public List<TimetableEntry> getEntries() {
        return entries;
    }

    public void setEntries(List<TimetableEntry> entries) {
        this.entries = entries != null ? entries : new ArrayList<>();
    }

    public ValidationReport getValidationReport() {
        return validationReport;
    }

    public void setValidationReport(ValidationReport validationReport) {
        this.validationReport = validationReport;
    }

    public String getPublishedBy() {
        return publishedBy;
    }

    public void setPublishedBy(String publishedBy) {
        this.publishedBy = publishedBy;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
