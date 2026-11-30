package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * User Identity Document
 * 
 * Account Uniqueness Strategy:
 * - Email is globally unique across all institutions.
 * - Username is scoped per institution: compound unique on { institutionId, username }.
 * - SUPER_ADMIN uses the reserved tenant identifier "GLOBAL".
 */
@Document(collection = "users")
@CompoundIndexes({
        @CompoundIndex(name = "inst_username_unique_idx", def = "{'institutionId': 1, 'username': 1}", unique = true),
        @CompoundIndex(name = "inst_role_idx", def = "{'institutionId': 1, 'role': 1}")
})
public class User {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory (use 'GLOBAL' for SUPER_ADMIN)")
    private String institutionId;

    @NotBlank(message = "username is mandatory")
    private String username;

    @NotBlank(message = "email is mandatory")
    @Email(message = "Invalid email format")
    @Indexed(unique = true)
    private String email;

    @NotBlank(message = "passwordHash is mandatory")
    private String passwordHash;

    @NotBlank(message = "fullName is mandatory")
    private String fullName;

    @NotNull(message = "role is mandatory")
    private UserRole role;

    private String profileRefId;

    private boolean active = true;

    private String securityStamp;

    private boolean mustChangePassword = false;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public User() {
    }

    public User(String institutionId, String username, String email, String passwordHash, String fullName, UserRole role) {
        this.institutionId = institutionId;
        this.username = username != null ? username.trim() : null;
        this.email = email != null ? email.trim().toLowerCase() : null;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username != null ? username.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : null;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getProfileRefId() {
        return profileRefId;
    }

    public void setProfileRefId(String profileRefId) {
        this.profileRefId = profileRefId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getSecurityStamp() {
        if (this.securityStamp == null || this.securityStamp.isBlank()) {
            return "INITIAL_STAMP_" + (this.getId() != null ? this.getId() : "DEFAULT");
        }
        return this.securityStamp;
    }

    public void setSecurityStamp(String securityStamp) {
        this.securityStamp = securityStamp;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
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
