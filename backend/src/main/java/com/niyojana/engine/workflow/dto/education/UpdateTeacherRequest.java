package com.niyojana.engine.workflow.dto.education;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.List;

public class UpdateTeacherRequest {

    private String employeeCode;

    private String fullName;

    private String department;

    @Email(message = "Invalid email format")
    private String email;

    @Min(value = 1, message = "maxWeeklyHours must be at least 1")
    @Max(value = 40, message = "maxWeeklyHours cannot exceed 40")
    private Integer maxWeeklyHours;

    @Min(value = 1, message = "maxDailyHours must be at least 1")
    @Max(value = 8, message = "maxDailyHours cannot exceed 8")
    private Integer maxDailyHours;

    private List<String> qualifiedSubjectIds;

    private Boolean active;

    public UpdateTeacherRequest() {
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

    public Integer getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public void setMaxWeeklyHours(Integer maxWeeklyHours) {
        this.maxWeeklyHours = maxWeeklyHours;
    }

    public Integer getMaxDailyHours() {
        return maxDailyHours;
    }

    public void setMaxDailyHours(Integer maxDailyHours) {
        this.maxDailyHours = maxDailyHours;
    }

    public List<String> getQualifiedSubjectIds() {
        return qualifiedSubjectIds;
    }

    public void setQualifiedSubjectIds(List<String> qualifiedSubjectIds) {
        this.qualifiedSubjectIds = qualifiedSubjectIds;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
