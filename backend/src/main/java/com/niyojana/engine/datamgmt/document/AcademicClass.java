package com.niyojana.engine.datamgmt.document;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Student group / section (e.g., CSE-5A)
 */
@Document(collection = "academic_classes")
@CompoundIndexes({
        @CompoundIndex(name = "inst_name_year_unique_idx", def = "{'institutionId': 1, 'name': 1, 'academicYear': 1}", unique = true),
        @CompoundIndex(name = "inst_dept_sem_idx", def = "{'institutionId': 1, 'department': 1, 'semester': 1}")
})
public class AcademicClass {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "name is mandatory (e.g., CSE-5A)")
    private String name;

    @Min(value = 1, message = "semester must be between 1 and 10")
    @Max(value = 10, message = "semester must be between 1 and 10")
    private int semester;

    @NotBlank(message = "department is mandatory")
    private String department;

    @Min(value = 1, message = "studentCount must be at least 1")
    private int studentCount;

    @NotBlank(message = "academicYear is mandatory (e.g., 2026-2027)")
    private String academicYear;

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public AcademicClass() {
    }

    public AcademicClass(String institutionId, String name, int semester, String department, int studentCount, String academicYear) {
        this.institutionId = institutionId;
        this.name = name;
        this.semester = semester;
        this.department = department;
        this.studentCount = studentCount;
        this.academicYear = academicYear;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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
