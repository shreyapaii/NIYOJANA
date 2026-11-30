package com.niyojana.engine.workflow.dto.education;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

public class CreateTeacherRequest {

    @NotBlank(message = "employeeCode is mandatory")
    private String employeeCode;

    @NotBlank(message = "fullName is mandatory")
    private String fullName;

    @NotBlank(message = "department is mandatory")
    private String department;

    @NotBlank(message = "email is mandatory")
    @Email(message = "Invalid email format")
    private String email;

    @Min(value = 1, message = "maxWeeklyHours must be at least 1")
    @Max(value = 40, message = "maxWeeklyHours cannot exceed 40")
    private int maxWeeklyHours = 20;

    @Min(value = 1, message = "maxDailyHours must be at least 1")
    @Max(value = 8, message = "maxDailyHours cannot exceed 8")
    private int maxDailyHours = 5;

    private List<String> qualifiedSubjectIds = new ArrayList<>();

    public CreateTeacherRequest() {
    }

    public CreateTeacherRequest(String employeeCode, String fullName, String department, String email,
                                int maxWeeklyHours, int maxDailyHours, List<String> qualifiedSubjectIds) {
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.department = department;
        this.email = email;
        this.maxWeeklyHours = maxWeeklyHours;
        this.maxDailyHours = maxDailyHours;
        this.qualifiedSubjectIds = qualifiedSubjectIds != null ? qualifiedSubjectIds : new ArrayList<>();
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public void setMaxWeeklyHours(int maxWeeklyHours) {
        this.maxWeeklyHours = maxWeeklyHours;
    }

    public int getMaxDailyHours() {
        return maxDailyHours;
    }

    public void setMaxDailyHours(int maxDailyHours) {
        this.maxDailyHours = maxDailyHours;
    }

    public List<String> getQualifiedSubjectIds() {
        return qualifiedSubjectIds;
    }

    public void setQualifiedSubjectIds(List<String> qualifiedSubjectIds) {
        this.qualifiedSubjectIds = qualifiedSubjectIds != null ? qualifiedSubjectIds : new ArrayList<>();
    }
}
