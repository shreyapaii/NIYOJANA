package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.embedded.OperatingHours;
import jakarta.validation.constraints.AssertFalse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Tenant Boundary Document
 * Reserved ID 'GLOBAL' is disallowed for real institutions.
 */
@Document(collection = "institutions")
public class Institution {

    public static final String GLOBAL_TENANT_ID = "GLOBAL";

    @Id
    private String id;

    @NotBlank(message = "Institution name is mandatory")
    private String name;

    @NotBlank(message = "Institution code is mandatory")
    @Indexed(unique = true)
    private String code;

    @Email(message = "Invalid contact email")
    private String contactEmail;

    private OperatingHours operatingHours = new OperatingHours("08:30", "17:00");

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    @LastModifiedDate
    private Instant updatedAt = Instant.now();

    public Institution() {
    }

    public Institution(String name, String code, String contactEmail) {
        this.name = name;
        this.code = code != null ? code.trim().toUpperCase() : null;
        this.contactEmail = contactEmail;
    }

    @AssertFalse(message = "'GLOBAL' is a reserved system identifier and cannot be used as an institution code or ID")
    public boolean isReservedGlobal() {
        return GLOBAL_TENANT_ID.equalsIgnoreCase(this.code) || GLOBAL_TENANT_ID.equalsIgnoreCase(this.id);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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
        this.code = code != null ? code.trim().toUpperCase() : null;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public OperatingHours getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(OperatingHours operatingHours) {
        this.operatingHours = operatingHours;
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

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
