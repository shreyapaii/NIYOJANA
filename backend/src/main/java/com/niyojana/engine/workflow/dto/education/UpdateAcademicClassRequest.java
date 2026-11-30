package com.niyojana.engine.workflow.dto.education;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class UpdateAcademicClassRequest {

    private String name;

    @Min(value = 1, message = "semester must be between 1 and 10")
    @Max(value = 10, message = "semester must be between 1 and 10")
    private Integer semester;

    private String department;

    @Min(value = 1, message = "studentCount must be at least 1")
    private Integer studentCount;

    private String academicYear;

    private Boolean active;

    public UpdateAcademicClassRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
