package com.niyojana.engine.workflow.dto.transport;

import jakarta.validation.constraints.NotBlank;

public class CreateBusDriverRequest {

    @NotBlank(message = "employeeCode is mandatory")
    private String employeeCode;

    @NotBlank(message = "fullName is mandatory")
    private String fullName;

    @NotBlank(message = "licenseNumber is mandatory")
    private String licenseNumber;

    @NotBlank(message = "contactNumber is mandatory")
    private String contactNumber;

    public CreateBusDriverRequest() {
    }

    public CreateBusDriverRequest(String employeeCode, String fullName, String licenseNumber, String contactNumber) {
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.licenseNumber = licenseNumber;
        this.contactNumber = contactNumber;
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
}
