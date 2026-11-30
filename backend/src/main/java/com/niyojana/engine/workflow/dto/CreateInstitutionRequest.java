package com.niyojana.engine.workflow.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CreateInstitutionRequest {

    @NotBlank(message = "Institution name is mandatory")
    private String name;

    @NotBlank(message = "Institution code is mandatory")
    @Pattern(regexp = "^(?!GLOBAL$)[A-Za-z0-9_-]+$", message = "Institution code must be alphanumeric and cannot be 'GLOBAL'")
    private String code;

    @Email(message = "Invalid contact email")
    private String contactEmail;

    private String openingTime = "08:30";
    private String closingTime = "17:00";

    public CreateInstitutionRequest() {}

    public CreateInstitutionRequest(String name, String code, String contactEmail) {
        this.name = name;
        this.code = code;
        this.contactEmail = contactEmail;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(String openingTime) {
        this.openingTime = openingTime;
    }

    public String getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(String closingTime) {
        this.closingTime = closingTime;
    }
}
