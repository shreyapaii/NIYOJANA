package com.niyojana;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.security.jwt.JwtTokenInvalidException;
import com.niyojana.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTests {

    private JwtTokenProvider tokenProvider;
    private User testUser;

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(null, 900);

        testUser = new User("inst-kle", "prof_sharma", "sharma@kletech.ac.in",
                "hashedPass", "Dr. Sharma", UserRole.TEACHER);
        testUser.setId("user-12345");
        testUser.setSecurityStamp("stamp-abcde-99999");
    }

    @Test
    @DisplayName("Verify JWT token generation embeds all required identity, tenant, and security claims")
    void testGenerateAccessTokenClaims() {
        String token = tokenProvider.generateAccessToken(testUser);
        assertNotNull(token);
        assertTrue(tokenProvider.validateToken(token));

        Claims claims = tokenProvider.parseAndValidateToken(token);
        assertEquals("user-12345", claims.getSubject());
        assertEquals("prof_sharma", claims.get("username"));
        assertEquals("sharma@kletech.ac.in", claims.get("email"));
        assertEquals("TEACHER", claims.get("role"));
        assertEquals("inst-kle", claims.get("institutionId"));
        assertEquals("stamp-abcde-99999", claims.get("stamp"));
    }

    @Test
    @DisplayName("Verify claim accessor methods correctly extract individual fields")
    void testClaimGetters() {
        String token = tokenProvider.generateAccessToken(testUser);

        assertEquals("user-12345", tokenProvider.getUserIdFromToken(token));
        assertEquals("prof_sharma", tokenProvider.getUsernameFromToken(token));
        assertEquals("sharma@kletech.ac.in", tokenProvider.getEmailFromToken(token));
        assertEquals(UserRole.TEACHER, tokenProvider.getRoleFromToken(token));
        assertEquals("inst-kle", tokenProvider.getInstitutionIdFromToken(token));
        assertEquals("stamp-abcde-99999", tokenProvider.getSecurityStampFromToken(token));
    }

    @Test
    @DisplayName("Verify tampered JWT token signature is rejected")
    void testTamperedTokenRejected() {
        String token = tokenProvider.generateAccessToken(testUser);
        String[] parts = token.split("\\.");
        // Alter one character of the signature
        String tamperedSignature = parts[2].substring(0, parts[2].length() - 2) + "==";
        String tamperedToken = parts[0] + "." + parts[1] + "." + tamperedSignature;

        assertFalse(tokenProvider.validateToken(tamperedToken));
        assertThrows(JwtTokenInvalidException.class, () ->
                tokenProvider.parseAndValidateToken(tamperedToken)
        );
    }
}
