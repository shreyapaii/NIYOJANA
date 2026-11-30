package com.niyojana.security.principal;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Engine 2: Web Interaction & Security
 * 
 * Authenticated Spring Security principal representing a cryptographically validated JWT session.
 * 
 * Role & Tenant Authorities:
 * - GrantedAuthority prefix: "ROLE_" + role.name() (e.g. ROLE_SUPER_ADMIN, ROLE_INSTITUTION_ADMIN).
 * - Multi-tenant isolation is enforced via institutionId.
 */
public class AuthenticatedUser implements UserDetails {

    private final String id;
    private final String username;
    private final String email;
    private final UserRole role;
    private final String institutionId;
    private final String securityStamp;
    private final List<GrantedAuthority> authorities;

    public AuthenticatedUser(
            String id,
            String username,
            String email,
            UserRole role,
            String institutionId,
            String securityStamp) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.username = Objects.requireNonNull(username, "username must not be null");
        this.email = email;
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.institutionId = Objects.requireNonNull(institutionId, "institutionId must not be null");
        this.securityStamp = securityStamp;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    public static AuthenticatedUser fromUser(User user) {
        return new AuthenticatedUser(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getInstitutionId(),
                user.getSecurityStamp()
        );
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public String getSecurityStamp() {
        return securityStamp;
    }

    public boolean isGlobal() {
        return "GLOBAL".equalsIgnoreCase(this.institutionId) || this.role == UserRole.SUPER_ADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null; // Stateless token-based authentication; credentials not stored in memory
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public String toString() {
        return "AuthenticatedUser{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", institutionId='" + institutionId + '\'' +
                '}';
    }
}
