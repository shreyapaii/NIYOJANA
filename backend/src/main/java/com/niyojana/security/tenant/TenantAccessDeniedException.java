package com.niyojana.security.tenant;

import org.springframework.security.access.AccessDeniedException;

/**
 * Thrown when a request violates multi-tenant boundaries or personal resource ownership.
 */
public class TenantAccessDeniedException extends AccessDeniedException {

    public TenantAccessDeniedException(String msg) {
        super(msg);
    }

    public TenantAccessDeniedException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
