package com.niyojana.security.jwt;

import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.security.principal.AuthenticatedUser;
import com.niyojana.security.service.SecurityStampService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Engine 2: Web Interaction & Security / Stage 4.3 JWT Authentication Filter
 * 
 * Spring Security OncePerRequestFilter that:
 * 1. Extracts JWT from Authorization: Bearer header.
 * 2. Cryptographically validates signature, expiration, and required claims.
 * 3. Enforces version-fenced security stamp validation against SecurityStampService.
 * 4. Rejects expired, invalid, revoked, or tampered tokens (401 Unauthorized).
 * 5. Fails closed on datastore outage.
 * 6. Creates AuthenticatedUser principal and establishes Spring SecurityContext.
 * 
 * Note on Architectural Separation:
 * This filter strictly manages cryptographic user authentication and SecurityContext.
 * It does NOT create, resolve, manage, or clear TenantContext (which is the sole responsibility
 * of the downstream TenantContextFilter).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityStampService securityStampService;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    public JwtAuthenticationFilter(
            JwtTokenProvider jwtTokenProvider,
            SecurityStampService securityStampService,
            JwtAuthenticationEntryPoint authenticationEntryPoint) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.securityStampService = securityStampService;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path == null || path.isBlank()) {
            path = request.getServletPath();
        }
        if (path == null) {
            return false;
        }
        // Public endpoints that do not require JWT processing
        return path.equals("/api/v1/auth/login") ||
               path.equals("/api/v1/auth/refresh") ||
               path.equals("/api/v1/auth/logout") ||
               path.equals("/api/v1/auth/refresh/logout") ||
               path.startsWith("/api/v1/health") ||
               path.equals("/error");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            String token = extractBearerToken(request);

            if (token != null) {
                processTokenAuthentication(token, request);
            }

            filterChain.doFilter(request, response);

        } catch (AuthenticationException e) {
            log.warn("Authentication failed for request {}: {}", request.getRequestURI(), e.getMessage());
            SecurityContextHolder.clearContext();
            authenticationEntryPoint.commence(request, response, e);
        }
    }

    /**
     * Extracts Bearer token from the Authorization header.
     */
    private String extractBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String token = authHeader.substring(BEARER_PREFIX.length()).trim();
            if (!token.isEmpty()) {
                return token;
            }
            throw new BadCredentialsException("Bearer token is empty in Authorization header");
        }
        return null;
    }

    /**
     * Cryptographically parses and validates token claims, verifies security stamp,
     * and sets Spring SecurityContext.
     */
    private void processTokenAuthentication(String token, HttpServletRequest request) {
        Claims claims;
        try {
            claims = jwtTokenProvider.parseAndValidateToken(token);
        } catch (JwtTokenExpiredException e) {
            throw new BadCredentialsException("JWT access token has expired", e);
        } catch (JwtTokenInvalidException e) {
            throw new BadCredentialsException("Invalid JWT access token", e);
        } catch (Exception e) {
            throw new BadCredentialsException("Failed to validate JWT token: " + e.getMessage(), e);
        }

        // Validate mandatory claims
        String userId = claims.getSubject();
        String username = claims.get("username", String.class);
        String email = claims.get("email", String.class);
        String roleStr = claims.get("role", String.class);
        String institutionId = claims.get("institutionId", String.class);
        String stamp = claims.get("stamp", String.class);

        if (userId == null || userId.isBlank() ||
            username == null || username.isBlank() ||
            roleStr == null || roleStr.isBlank() ||
            institutionId == null || institutionId.isBlank() ||
            stamp == null || stamp.isBlank()) {
            throw new BadCredentialsException("JWT token is missing mandatory security claims");
        }

        UserRole role;
        try {
            role = UserRole.valueOf(roleStr);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("Invalid role claim in JWT token: " + roleStr, e);
        }

        // Validate security stamp with version-fenced fail-closed service
        boolean stampValid = securityStampService.validateSecurityStamp(userId, stamp);
        if (!stampValid) {
            throw new BadCredentialsException("Security stamp mismatch: session revoked or security state changed");
        }

        // Establish Authenticated Principal in Spring SecurityContext
        AuthenticatedUser principal = new AuthenticatedUser(
                userId,
                username,
                email,
                role,
                institutionId,
                stamp
        );

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }
}
