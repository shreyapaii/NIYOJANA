package com.niyojana.security.jwt;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * JWT Access Token Provider implementing RFC 7519 standard with HMAC-SHA256 signing.
 * 
 * Token claims:
 * - sub: User ID
 * - username: User account username
 * - email: User account email
 * - role: UserRole enum name
 * - institutionId: Institution tenant identifier ("GLOBAL" for SUPER_ADMIN)
 * - stamp: Security stamp for revocation validation
 */
@Component
public class JwtTokenProvider {

    private final SecretKey signingKey;
    private final Duration accessTokenExpiration;
    private final long clockSkewSeconds;

    @org.springframework.beans.factory.annotation.Autowired
    public JwtTokenProvider(
            @Value("${security.jwt.secret:}") String jwtSecret,
            @Value("${security.jwt.expiration-seconds:900}") long expirationSeconds,
            @Value("${security.jwt.clock-skew-seconds:0}") long clockSkewSeconds) {
        
        byte[] secretBytes;
        if (jwtSecret != null && jwtSecret.trim().length() >= 32) {
            secretBytes = jwtSecret.trim().getBytes(StandardCharsets.UTF_8);
        } else {
            // Default 256-bit secret for local development/testing
            secretBytes = "NiyojanaEducationalTransportScheduling2026SecureJwtSecretKeyMustBe32Bytes!".getBytes(StandardCharsets.UTF_8);
        }

        this.signingKey = Keys.hmacShaKeyFor(secretBytes);
        this.accessTokenExpiration = Duration.ofSeconds(expirationSeconds);
        this.clockSkewSeconds = Math.max(0, clockSkewSeconds);
    }

    public JwtTokenProvider(String jwtSecret, long expirationSeconds) {
        this(jwtSecret, expirationSeconds, 0);
    }

    /**
     * Generates a signed JWT access token for the given authenticated user.
     */
    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(accessTokenExpiration);

        return Jwts.builder()
                .subject(user.getId())
                .claim("username", user.getUsername())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("institutionId", user.getInstitutionId())
                .claim("stamp", user.getSecurityStamp())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Parses and verifies signature, format, and expiration of the provided JWT token.
     */
    public Claims parseAndValidateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .clockSkewSeconds(clockSkewSeconds)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new JwtTokenExpiredException("JWT access token has expired", e);
        } catch (JwtException | IllegalArgumentException e) {
            throw new JwtTokenInvalidException("Invalid JWT access token: " + e.getMessage(), e);
        }
    }

    public boolean validateToken(String token) {
        try {
            parseAndValidateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getUserIdFromToken(String token) {
        return parseAndValidateToken(token).getSubject();
    }

    public String getUsernameFromToken(String token) {
        return parseAndValidateToken(token).get("username", String.class);
    }

    public String getEmailFromToken(String token) {
        return parseAndValidateToken(token).get("email", String.class);
    }

    public UserRole getRoleFromToken(String token) {
        String roleStr = parseAndValidateToken(token).get("role", String.class);
        return UserRole.valueOf(roleStr);
    }

    public String getInstitutionIdFromToken(String token) {
        return parseAndValidateToken(token).get("institutionId", String.class);
    }

    public String getSecurityStampFromToken(String token) {
        return parseAndValidateToken(token).get("stamp", String.class);
    }

    public long getExpirationSeconds() {
        return accessTokenExpiration.getSeconds();
    }
}
