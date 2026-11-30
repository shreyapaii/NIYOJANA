package com.niyojana.engine.workflow.dto.education;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class CreateAcademicClassRequest {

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

    public CreateAcademicClassRequest() {
    }

    public CreateAcademicClassRequest(String name, int semester, String department, int studentCount, String academicYear) {
        this.name = name;
        this.semester = semester;
        this.department = department;
        this.studentCount = studentCount;
        this.academicYear = academicYear;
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
}
