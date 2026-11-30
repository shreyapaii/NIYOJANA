package com.niyojana.security.tenant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.niyojana.engine.datamgmt.document.Institution;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.InstitutionRepository;
import com.niyojana.security.jwt.CustomAccessDeniedHandler;
import com.niyojana.security.principal.AuthenticatedUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Engine 2: Web Interaction & Workflow Engine / Stage 4.2 Tenant Context Enforcement
 * 
 * Spring Security OncePerRequestFilter that:
 * 1. Runs AFTER JwtAuthenticationFilter in the security filter chain.
 * 2. Reads the ALREADY-AUTHENTICATED principal from SecurityContextHolder.
 *    (Does NOT parse JWTs or authenticate users).
 * 3. Enforces multi-tenant isolation rules:
 *    - Institutional users are strictly bound to their authenticated institutionId.
 *    - Cross-tenant targeting attempts by institutional users are rejected with HTTP 403 Forbidden.
 *    - Super Admin institution targeting (via X-Target-Institution-Id header) must be explicitly
 *      authorized; unconditional cross-tenant access is prohibited.
 *    - Validates that targeted institutions exist and are currently active via mandatory InstitutionRepository.
 *    - Fails closed with HTTP 503 Service Unavailable if datastore lookup fails during targeting.
 * 4. Establishes the thread-bound TenantContext via TenantContextHolder.
 * 5. Executes the downstream filter chain.
 * 6. Intercepts any AccessDeniedException to reliably emit the standardized HTTP 403 JSON response
 *    before Spring's ExceptionTranslationFilter, preventing escape as HTTP 500.
 * 7. Guarantees TenantContext cleanup in a finally block after every request and exception.
 */
@Component
public class TenantContextFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantContextFilter.class);
    public static final String TARGET_INSTITUTION_HEADER = "X-Target-Institution-Id";

    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final InstitutionRepository institutionRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public TenantContextFilter(
            CustomAccessDeniedHandler accessDeniedHandler,
            InstitutionRepository institutionRepository,
            ObjectMapper objectMapper) {
        this.accessDeniedHandler = Objects.requireNonNull(accessDeniedHandler, "accessDeniedHandler must not be null");
        this.institutionRepository = Objects.requireNonNull(institutionRepository, "institutionRepository must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()
                    && authentication.getPrincipal() instanceof AuthenticatedUser principal) {

                TenantContext tenantContext = resolveTenantContext(principal, request);
                TenantContextHolder.setContext(tenantContext);
            }

            filterChain.doFilter(request, response);

        } catch (TenantDatastoreUnavailableException e) {
            log.error("Tenant datastore unavailable in TenantContextFilter for request {}: {}", request.getRequestURI(), e.getMessage());
            TenantContextHolder.clearContext();
            if (!response.isCommitted()) {
                writeServiceUnavailableResponse(request, response, e.getMessage());
            }
        } catch (AccessDeniedException e) {
            log.warn("Access denied in TenantContextFilter for request {}: {}", request.getRequestURI(), e.getMessage());
            TenantContextHolder.clearContext();
            if (!response.isCommitted()) {
                accessDeniedHandler.handle(request, response, e);
            }
        } finally {
            // Mandatory ThreadLocal cleanup after every request and exception
            TenantContextHolder.clearContext();
        }
    }

    /**
     * Resolves TenantContext strictly from the already-authenticated principal and explicitly
     * authorized targeting rules.
     */
    private TenantContext resolveTenantContext(AuthenticatedUser principal, HttpServletRequest request) {
        String userInstitutionId = principal.getInstitutionId();
        UserRole role = principal.getRole();
        String targetHeader = request.getHeader(TARGET_INSTITUTION_HEADER);
        String targetInstitutionId = (targetHeader != null && !targetHeader.isBlank()) ? targetHeader.trim() : null;

        if (role == UserRole.SUPER_ADMIN) {
            // Super Admin: if target header is provided, explicitly authorize and set target tenant.
            // If no target header provided, operate in GLOBAL platform tenant.
            if (targetInstitutionId != null) {
                validateTargetInstitution(targetInstitutionId);
                log.debug("Super Admin '{}' explicitly targeting institution '{}'", principal.getUsername(), targetInstitutionId);
                return TenantContext.of(userInstitutionId, principal.getId(), principal.getUsername(), role, targetInstitutionId);
            } else {
                return TenantContext.of(userInstitutionId, principal.getId(), principal.getUsername(), role, null);
            }
        } else {
            // Institutional user: cannot target any other institution under any circumstances
            if (targetInstitutionId != null && !targetInstitutionId.equalsIgnoreCase(userInstitutionId)) {
                throw new TenantAccessDeniedException(String.format(
                        "Unauthorized institution targeting: user '%s' belongs to '%s' and cannot target '%s'",
                        principal.getUsername(), userInstitutionId, targetInstitutionId
                ));
            }
            return TenantContext.of(userInstitutionId, principal.getId(), principal.getUsername(), role, null);
        }
    }

    /**
     * Validates that the targeted institution exists and is currently active.
     * Enforces fail-closed semantics on datastore outages.
     */
    private void validateTargetInstitution(String targetInstitutionId) {
        Optional<Institution> institutionOpt;
        try {
            institutionOpt = institutionRepository.findById(targetInstitutionId);
            if (institutionOpt.isEmpty()) {
                institutionOpt = institutionRepository.findByCodeIgnoreCase(targetInstitutionId);
            }
        } catch (DataAccessException e) {
            log.error("Fail-closed: MongoDB DataAccessException during institution targeting lookup for '{}'", targetInstitutionId, e);
            throw new TenantDatastoreUnavailableException("Tenant verification datastore unavailable (fail-closed)", e);
        } catch (Exception e) {
            log.error("Fail-closed: Unexpected exception during institution targeting lookup for '{}'", targetInstitutionId, e);
            throw new TenantDatastoreUnavailableException("Tenant verification datastore error (fail-closed)", e);
        }

        if (institutionOpt.isEmpty()) {
            throw new TenantAccessDeniedException(String.format(
                    "Target institution '%s' does not exist", targetInstitutionId
            ));
        }

        Institution institution = institutionOpt.get();
        if (!institution.isActive()) {
            throw new TenantAccessDeniedException(String.format(
                    "Target institution '%s' is inactive or suspended", targetInstitutionId
            ));
        }
    }

    /**
     * Writes standardized HTTP 503 Service Unavailable JSON response on datastore failure.
     */
    private void writeServiceUnavailableResponse(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("status", HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        body.put("error", "Service Unavailable");
        body.put("message", message != null ? message : "Tenant verification datastore unavailable (fail-closed)");
        body.put("path", request.getRequestURI());
        body.put("timestamp", Instant.now().toString());

        byte[] bytes = objectMapper.writeValueAsBytes(body);
        try {
            response.getOutputStream().write(bytes);
        } catch (IllegalStateException e) {
            response.getWriter().write(new String(bytes, StandardCharsets.UTF_8));
        }
    }
}
