package com.niyojana.engine.datamgmt.document;

import jakarta.validation.constraints.Email;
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
import java.util.ArrayList;
import java.util.List;

@Document(collection = "teachers")
@CompoundIndexes({
        @CompoundIndex(name = "inst_emp_code_unique_idx", def = "{'institutionId': 1, 'employeeCode': 1}", unique = true),
        @CompoundIndex(name = "inst_dept_idx", def = "{'institutionId': 1, 'department': 1}")
})
public class Teacher {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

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

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public Teacher() {
    }

    public Teacher(String institutionId, String employeeCode, String fullName, String department, String email) {
        this.institutionId = institutionId;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.department = department;
        this.email = email;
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
