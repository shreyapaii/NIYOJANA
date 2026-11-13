package com.niyojana.engine.datamgmt.document;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "bus_drivers")
@CompoundIndexes({
        @CompoundIndex(name = "inst_driver_emp_unique_idx", def = "{'institutionId': 1, 'employeeCode': 1}", unique = true),
        @CompoundIndex(name = "inst_driver_lic_unique_idx", def = "{'institutionId': 1, 'licenseNumber': 1}", unique = true)
})
public class BusDriver {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "employeeCode is mandatory")
    private String employeeCode;

    @NotBlank(message = "fullName is mandatory")
    private String fullName;

    @NotBlank(message = "licenseNumber is mandatory")
    private String licenseNumber;

    @NotBlank(message = "contactNumber is mandatory")
    private String contactNumber;

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public BusDriver() {
    }

    public BusDriver(String institutionId, String employeeCode, String fullName, String licenseNumber, String contactNumber) {
        this.institutionId = institutionId;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.licenseNumber = licenseNumber;
        this.contactNumber = contactNumber;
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

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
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
