package com.niyojana.security.tenant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ThreadLocal container for the active request's TenantContext.
 * 
 * Guarantees clean isolation per worker thread and provides mandatory cleanup
 * via clear() within filter try-finally blocks.
 */
public final class TenantContextHolder {

    private static final Logger log = LoggerFactory.getLogger(TenantContextHolder.class);
    private static final ThreadLocal<TenantContext> CONTEXT_HOLDER = new ThreadLocal<>();

    private TenantContextHolder() {}

    public static void setContext(TenantContext context) {
        if (context == null) {
            clearContext();
        } else {
            CONTEXT_HOLDER.set(context);
        }
    }

    public static TenantContext getContext() {
        return CONTEXT_HOLDER.get();
    }

    public static TenantContext requireContext() {
        TenantContext ctx = CONTEXT_HOLDER.get();
        if (ctx == null) {
            throw new TenantAccessDeniedException("No authenticated tenant context present in the current thread");
        }
        return ctx;
    }

    public static String getInstitutionId() {
        TenantContext ctx = getContext();
        return ctx != null ? ctx.institutionId() : null;
    }

    public static String getActiveTenantId() {
        TenantContext ctx = getContext();
        return ctx != null ? ctx.getActiveTenantId() : null;
    }

    public static String getTargetInstitutionId() {
        TenantContext ctx = getContext();
        return ctx != null ? ctx.targetInstitutionId() : null;
    }

    public static String getUserId() {
        TenantContext ctx = getContext();
        return ctx != null ? ctx.userId() : null;
    }

    public static boolean isGlobal() {
        TenantContext ctx = getContext();
        return ctx != null && ctx.isGlobal();
    }

    public static void clearContext() {
        CONTEXT_HOLDER.remove();
    }
}
