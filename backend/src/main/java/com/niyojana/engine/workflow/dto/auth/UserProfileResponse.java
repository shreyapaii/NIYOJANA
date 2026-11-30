package com.niyojana.engine.workflow.dto.auth;

import com.niyojana.engine.datamgmt.enums.UserRole;

import java.util.List;

public class UserProfileResponse {

    private String userId;
    private String username;
    private String email;
    private UserRole role;
    private String institutionId;
    private String activeTenantId;
    private boolean isGlobal;
    private List<String> authorities;

    public UserProfileResponse() {
    }

    public UserProfileResponse(
            String userId,
            String username,
            String email,
            UserRole role,
            String institutionId,
            String activeTenantId,
            boolean isGlobal,
            List<String> authorities) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
        this.institutionId = institutionId;
        this.activeTenantId = activeTenantId;
        this.isGlobal = isGlobal;
        this.authorities = authorities;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(String institutionId) {
        this.institutionId = institutionId;
    }

    public String getActiveTenantId() {
        return activeTenantId;
    }

    public void setActiveTenantId(String activeTenantId) {
        this.activeTenantId = activeTenantId;
    }

    public boolean isGlobal() {
        return isGlobal;
    }

    public void setGlobal(boolean global) {
        isGlobal = global;
    }

    public List<String> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(List<String> authorities) {
        this.authorities = authorities;
    }
}
