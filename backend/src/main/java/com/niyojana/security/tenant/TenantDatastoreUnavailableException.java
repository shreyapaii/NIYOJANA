package com.niyojana.security.tenant;

/**
 * Thrown when the multi-tenant datastore is unavailable during tenant verification,
 * triggering a fail-closed HTTP 503 Service Unavailable response.
 */
public class TenantDatastoreUnavailableException extends RuntimeException {

    public TenantDatastoreUnavailableException(String message) {
        super(message);
    }

    public TenantDatastoreUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
