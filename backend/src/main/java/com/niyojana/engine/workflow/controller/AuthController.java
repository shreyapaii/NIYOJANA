package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.workflow.dto.auth.LoginRequest;
import com.niyojana.engine.workflow.dto.auth.LoginResponse;
import com.niyojana.engine.workflow.dto.auth.TokenRefreshResponse;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.security.service.AuthService;
import com.niyojana.security.util.CookieUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

/**
 * Engine 2: Web Interaction & Workflow Engine
 * Authentication REST Controller for user login, token refresh, and session logout.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final boolean cookieSecure;
    private final String cookiePath;

    @Autowired
    public AuthController(
            AuthService authService,
            @Value("${security.cookie.secure:false}") boolean cookieSecure,
            @Value("${security.cookie.path:/api/v1/auth}") String cookiePath) {
        this.authService = authService;
        this.cookieSecure = cookieSecure;
        this.cookiePath = cookiePath != null && !cookiePath.isBlank() ? cookiePath.trim() : CookieUtils.REFRESH_COOKIE_PATH;
    }

    /**
     * Authenticates user credentials and emits JWT access token + refresh cookie.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String ipAddress = resolveClientIp(httpRequest);
        String userAgent = httpRequest.getHeader(HttpHeaders.USER_AGENT);

        AuthService.AuthResult result = authService.login(request, ipAddress, userAgent);

        // Attach refresh token as HttpOnly, SameSite=Strict cookie scoped to /api/v1/auth
        boolean isSecure = resolveIsSecure(httpRequest);
        ResponseCookie cookie = CookieUtils.createRefreshTokenCookie(
                result.rawRefreshToken(), cookiePath, 7 * 24 * 3600, isSecure);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(result.response());
    }

    /**
     * Rotates refresh token within the scoped cookie path and issues a fresh JWT access token.
     */
    @PostMapping("/refresh")
    public ResponseEntity<TokenRefreshResponse> refresh(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String rawRefreshToken = resolveRefreshToken(httpRequest);
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is missing from cookie and request header");
        }

        String ipAddress = resolveClientIp(httpRequest);
        String userAgent = httpRequest.getHeader(HttpHeaders.USER_AGENT);

        AuthService.RefreshAuthResult result = authService.refreshToken(rawRefreshToken, ipAddress, userAgent);

        // Re-issue updated or recovered refresh token in Set-Cookie
        boolean isSecure = resolveIsSecure(httpRequest);
        ResponseCookie cookie = CookieUtils.createRefreshTokenCookie(
                result.rawRefreshToken(), cookiePath, 7 * 24 * 3600, isSecure);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(result.response());
    }

    /**
     * Explicit session logout: revokes the active session family and clears browser cookie.
     * 
     * Handles:
     * - Direct browser invocation to /api/v1/auth/logout (receives cookie via Path=/api/v1/auth).
     * - Sub-path invocation to /api/v1/auth/refresh/logout.
     * - Non-browser / Bearer token invocation via Authorization header.
     * - Exact RFC 6265 deletion parity with Max-Age=0.
     */
    @PostMapping({"/logout", "/refresh/logout"})
    public ResponseEntity<ApiResponse> logout(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String rawRefreshToken = resolveRefreshToken(httpRequest);
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            // Revoke specific session family via refresh token
            authService.logout(rawRefreshToken);
        } else {
            // Fallback: revoke session via Bearer access token if provided
            String authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String accessToken = authHeader.substring(7).trim();
                authService.logoutByAccessToken(accessToken);
            }
        }

        // Evict cookie with exact RFC 6265 matching attributes and maxAge(0)
        boolean isSecure = resolveIsSecure(httpRequest);
        ResponseCookie clearCookie = CookieUtils.deleteRefreshTokenCookie(cookiePath, isSecure);
        httpResponse.addHeader(HttpHeaders.SET_COOKIE, clearCookie.toString());

        // Also emit deletion for legacy /api/v1/auth/refresh path to clean up any existing browser cookies
        if (!CookieUtils.LEGACY_REFRESH_COOKIE_PATH.equals(cookiePath)) {
            ResponseCookie clearLegacyCookie = CookieUtils.deleteRefreshTokenCookie(
                    CookieUtils.LEGACY_REFRESH_COOKIE_PATH, isSecure);
            httpResponse.addHeader(HttpHeaders.SET_COOKIE, clearLegacyCookie.toString());
        }

        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }

    /**
     * Resolves refresh token from HttpOnly cookie first, then falls back to X-Refresh-Token header.
     */
    private String resolveRefreshToken(HttpServletRequest request) {
        String tokenFromCookie = CookieUtils.extractCookie(request, CookieUtils.REFRESH_COOKIE_NAME);
        if (tokenFromCookie != null && !tokenFromCookie.isBlank()) {
            return tokenFromCookie;
        }
        return request.getHeader("X-Refresh-Token");
    }

    /**
     * Determines whether the response must mark cookies as Secure.
     * Evaluates configured property, native TLS request status, and reverse proxy headers.
     */
    private boolean resolveIsSecure(HttpServletRequest request) {
        return cookieSecure
                || request.isSecure()
                || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
    }

    /**
     * Extracts client IP safely supporting X-Forwarded-For reverse proxy headers.
     */
    private String resolveClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "127.0.0.1";
    }
}
