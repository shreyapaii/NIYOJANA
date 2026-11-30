package com.niyojana.security.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseCookie;

/**
 * Cookie Utilities enforcing RFC 6265 exact attribute parity for creation and deletion.
 * 
 * Cookie Path Scoping:
 * - Scoped to /api/v1/auth so that all authentication endpoints (login, refresh, logout)
 *   can access and manage the refresh cookie while preventing leakage to domain APIs
 *   (/api/v1/education/**, /api/v1/transport/**, etc.).
 */
public final class CookieUtils {

    public static final String REFRESH_COOKIE_NAME = "niyojana_refresh_token";
    public static final String REFRESH_COOKIE_PATH = "/api/v1/auth";
    public static final String LEGACY_REFRESH_COOKIE_PATH = "/api/v1/auth/refresh";

    private CookieUtils() {
    }

    /**
     * Builds RFC 6265 compliant refresh-token cookie scoped to /api/v1/auth.
     */
    public static ResponseCookie createRefreshTokenCookie(String token, long maxAgeSeconds, boolean secure) {
        return createRefreshTokenCookie(token, REFRESH_COOKIE_PATH, maxAgeSeconds, secure);
    }

    /**
     * Builds RFC 6265 compliant refresh-token cookie with explicit path.
     */
    public static ResponseCookie createRefreshTokenCookie(String token, String path, long maxAgeSeconds, boolean secure) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(path)
                .maxAge(maxAgeSeconds)
                .build();
    }

    /**
     * Builds RFC 6265 exact deletion cookie matching Name, Path, Domain, and Secure attributes with maxAge(0).
     */
    public static ResponseCookie deleteRefreshTokenCookie(boolean secure) {
        return deleteRefreshTokenCookie(REFRESH_COOKIE_PATH, secure);
    }

    /**
     * Builds RFC 6265 exact deletion cookie with explicit path matching creation path with maxAge(0).
     */
    public static ResponseCookie deleteRefreshTokenCookie(String path, boolean secure) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(path)
                .maxAge(0)
                .build();
    }

    /**
     * Extracts named cookie value from the incoming request.
     */
    public static String extractCookie(HttpServletRequest request, String cookieName) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
