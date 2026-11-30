package com.niyojana.engine.workflow.dto.education;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class GenerateTimetableRequest {

    @NotBlank(message = "academicYear is mandatory (e.g., 2026-2027)")
    private String academicYear;

    @Min(value = 1, message = "semester must be at least 1")
    private int semester;

    @NotBlank(message = "department is mandatory")
    private String department;

    private Long maxSearchDurationSeconds = 30L;

    public GenerateTimetableRequest() {
    }

    public GenerateTimetableRequest(String academicYear, int semester, String department, Long maxSearchDurationSeconds) {
        this.academicYear = academicYear;
        this.semester = semester;
        this.department = department;
        this.maxSearchDurationSeconds = maxSearchDurationSeconds != null ? maxSearchDurationSeconds : 30L;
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

    public Long getMaxSearchDurationSeconds() {
        return maxSearchDurationSeconds;
    }

    public void setMaxSearchDurationSeconds(Long maxSearchDurationSeconds) {
        this.maxSearchDurationSeconds = maxSearchDurationSeconds;
    }
}
