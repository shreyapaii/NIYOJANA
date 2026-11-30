package com.niyojana.security.tenant;

import com.niyojana.engine.datamgmt.enums.UserRole;

import java.util.Objects;

/**
 * Engine 2 (Web Interaction) + Engine 4 (Scheduling Data Management)
 * 
 * Immutable Tenant Context representing the security boundaries of an authenticated request.
 * 
 * Invariants:
 * 1. Derived Exclusively from Authenticated Principal:
 *    Populated strictly from the validated security principal in SecurityContext.
 * 2. Multi-Tenant Isolation:
 *    Institutional users (INSTITUTION_ADMIN, TEACHER, STUDENT, TRANSPORT_COORDINATOR, DRIVER)
 *    are strictly confined to their own institutionId.
 * 3. Authorized Super Admin Targeting:
 *    A SUPER_ADMIN does NOT possess unconditional cross-tenant access. By default, SUPER_ADMIN
 *    operates in GLOBAL platform mode. To access institutional resources, the target institution
 *    must be explicitly authorized and targeted via targetInstitutionId.
 * 4. Personal Event Boundary:
 *    Personal events belong strictly to userId. Institutional administrators possess zero access
 *    to personal events; cross-user administrative access to personal schedules is prohibited.
 */
public record TenantContext(
        String institutionId,
        String userId,
        String username,
        UserRole role,
        String targetInstitutionId
) {
    public static final String GLOBAL_TENANT_ID = "GLOBAL";

    public TenantContext {
        Objects.requireNonNull(institutionId, "institutionId must not be null in TenantContext");
        Objects.requireNonNull(userId, "userId must not be null in TenantContext");
        Objects.requireNonNull(username, "username must not be null in TenantContext");
        Objects.requireNonNull(role, "role must not be null in TenantContext");
    }

    public static TenantContext of(String institutionId, String userId, String username, UserRole role) {
        return new TenantContext(institutionId, userId, username, role, null);
    }

    public static TenantContext of(String institutionId, String userId, String username, UserRole role, String targetInstitutionId) {
        return new TenantContext(institutionId, userId, username, role, targetInstitutionId);
    }

    public boolean isGlobal() {
        return GLOBAL_TENANT_ID.equalsIgnoreCase(this.institutionId) && (targetInstitutionId == null || targetInstitutionId.isBlank());
    }

    public boolean isTargeted() {
        return targetInstitutionId != null && !targetInstitutionId.isBlank();
    }

    public String getActiveTenantId() {
        return targetInstitutionId != null && !targetInstitutionId.isBlank()
                ? targetInstitutionId
                : institutionId;
    }

    /**
     * Checks if access to target institution is permitted under the active context.
     * Note: SUPER_ADMIN does NOT have unconditional access; they can only access the institution
     * that has been explicitly targeted or active.
     */
    public boolean canAccessInstitution(String targetId) {
        if (targetId == null || targetId.isBlank()) {
            return false;
        }
        return getActiveTenantId().equalsIgnoreCase(targetId);
    }

    public void enforceInstitutionAccess(String targetId) {
        if (!canAccessInstitution(targetId)) {
            throw new TenantAccessDeniedException(String.format(
                    "Tenant isolation violation: active tenant context '%s' (role '%s') cannot access tenant '%s'",
                    getActiveTenantId(), role, targetId
            ));
        }
    }

    /**
     * Checks if access to a personal event is permitted.
     * Personal events belong STRICTLY to userId.
     * Institutional administrators and other users have ZERO access to personal events.
     */
    public boolean canAccessPersonalEvent(String eventOwnerUserId) {
        if (eventOwnerUserId == null || eventOwnerUserId.isBlank()) {
            return false;
        }
        return this.userId.equals(eventOwnerUserId);
    }

    public boolean canAccessUserResource(String resourceOwnerUserId) {
        return canAccessPersonalEvent(resourceOwnerUserId);
    }

    public void enforcePersonalEventAccess(String eventOwnerUserId) {
        if (!canAccessPersonalEvent(eventOwnerUserId)) {
            throw new TenantAccessDeniedException(String.format(
                    "Personal event isolation violation: user '%s' cannot access personal events owned by '%s'; institutional administrator access is prohibited",
                    userId, eventOwnerUserId
            ));
        }
    }

    public void enforceUserOwnership(String resourceOwnerUserId) {
        enforcePersonalEventAccess(resourceOwnerUserId);
    }
}
