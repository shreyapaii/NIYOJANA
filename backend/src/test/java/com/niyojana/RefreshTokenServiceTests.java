package com.niyojana;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.document.UserSession;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.UserSessionRepository;
import com.niyojana.security.crypto.TokenEncryptionService;
import com.niyojana.security.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.security.authentication.BadCredentialsException;

import java.lang.reflect.Proxy;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenServiceTests {

    private final Map<String, UserSession> sessionStore = new ConcurrentHashMap<>();
    private final AtomicBoolean updateFirstCalled = new AtomicBoolean(false);

    private UserSessionRepository sessionRepository;
    private MongoOperations mongoOperations;
    private TokenEncryptionService encryptionService;
    private RefreshTokenService refreshTokenService;

    private User testUser;

    @BeforeEach
    void setUp() {
        sessionStore.clear();
        updateFirstCalled.set(false);

        // Native Java Dynamic Proxy for UserSessionRepository
        sessionRepository = (UserSessionRepository) Proxy.newProxyInstance(
                UserSessionRepository.class.getClassLoader(),
                new Class<?>[]{UserSessionRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        UserSession s = (UserSession) args[0];
                        sessionStore.put(s.getId(), s);
                        return s;
                    }
                    if ("findById".equals(method.getName())) {
                        String id = (String) args[0];
                        return Optional.ofNullable(sessionStore.get(id));
                    }
                    return null;
                }
        );

        // Native Java Dynamic Proxy for MongoOperations (findAndModify, updateFirst)
        mongoOperations = (MongoOperations) Proxy.newProxyInstance(
                MongoOperations.class.getClassLoader(),
                new Class<?>[]{MongoOperations.class},
                (proxy, method, args) -> {
                    if ("findAndModify".equals(method.getName())) {
                        // Simulate atomic findAndModify
                        String id = (String) sessionStore.keySet().iterator().next();
                        UserSession current = sessionStore.get(id);
                        if (current != null) {
                            current.setCurrentSequence(current.getCurrentSequence() + 1);
                            return current;
                        }
                        return null;
                    }
                    if ("updateFirst".equals(method.getName())) {
                        updateFirstCalled.set(true);
                        return null;
                    }
                    return null;
                }
        );

        encryptionService = new TokenEncryptionService(null, "v1");
        refreshTokenService = new RefreshTokenService(sessionRepository, mongoOperations, encryptionService);

        testUser = new User("inst-kle", "admin", "admin@kletech.ac.in", "hash", "Admin", UserRole.INSTITUTION_ADMIN);
        testUser.setId("user-001");
    }

    @Test
    @DisplayName("Verify session creation generates structured token and stores only hash + encrypted payload")
    void testCreateSession() {
        RefreshTokenService.SessionTokenResult result = refreshTokenService.createSession(testUser, "192.168.1.100", "Mozilla/5.0");

        assertNotNull(result.rawRefreshToken());
        RefreshTokenService.TokenParts parts = refreshTokenService.parseRawToken(result.rawRefreshToken());
        assertEquals(1L, parts.sequence());

        UserSession saved = sessionStore.get(parts.sessionFamilyId());
        assertNotNull(saved, "Session document must be persisted in repository");
        assertEquals(parts.sessionFamilyId(), saved.getId());
        assertEquals("user-001", saved.getUserId());
        assertEquals("inst-kle", saved.getInstitutionId());
        assertEquals(refreshTokenService.hashToken(result.rawRefreshToken()), saved.getCurrentRefreshTokenHash());
        assertNotNull(saved.getEncryptedCurrentRefreshToken());
        assertEquals("192.168.1.100", saved.getLastRotatedIpAddress());
        assertEquals("Mozilla/5.0", saved.getLastRotatedUserAgent());
    }

    @Test
    @DisplayName("Verify primary rotation executes atomic update and advances sequence")
    void testPrimaryRotationSuccess() {
        String sessionFamilyId = "session-fam-001";
        String rawToken = sessionFamilyId + ".1.secretAlpha123";
        String currentHash = refreshTokenService.hashToken(rawToken);

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("user-001");
        session.setInstitutionId("inst-kle");
        session.setCurrentSequence(1L);
        session.setCurrentRefreshTokenHash(currentHash);
        session.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        sessionStore.put(sessionFamilyId, session);

        RefreshTokenService.RotationResult result = refreshTokenService.rotateToken(rawToken, "192.168.1.100", "Mozilla/5.0");

        assertNotNull(result.rawRefreshToken());
        RefreshTokenService.TokenParts newParts = refreshTokenService.parseRawToken(result.rawRefreshToken());
        assertEquals(sessionFamilyId, newParts.sessionFamilyId());
        assertEquals(2L, newParts.sequence());
        assertFalse(result.isIdempotentRecovery());
    }

    @Test
    @DisplayName("Verify idempotent recovery: immediate predecessor within 10s grace window returns active successor")
    void testIdempotentRecoveryWithinGraceWindow() {
        String sessionFamilyId = "session-fam-002";
        String oldToken = sessionFamilyId + ".1.oldSecret123";
        String oldHash = refreshTokenService.hashToken(oldToken);

        String activeToken = sessionFamilyId + ".2.activeSecret456";
        String encryptedActive = encryptionService.encrypt(activeToken, sessionFamilyId);

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("user-001");
        session.setInstitutionId("inst-kle");
        session.setCurrentSequence(2L);
        session.setPreviousRefreshTokenHash(oldHash);
        session.setCurrentRefreshTokenHash(refreshTokenService.hashToken(activeToken));
        session.setEncryptedCurrentRefreshToken(encryptedActive);
        session.setLastRotatedAt(Instant.now().minusMillis(2000)); // 2 seconds ago (< 10s grace)
        session.setLastRotatedIpAddress("192.168.1.100");
        session.setLastRotatedUserAgent("Mozilla/5.0");
        session.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        sessionStore.put(sessionFamilyId, session);

        RefreshTokenService.RotationResult result = refreshTokenService.rotateToken(oldToken, "192.168.1.100", "Mozilla/5.0");

        assertTrue(result.isIdempotentRecovery());
        assertEquals(activeToken, result.rawRefreshToken());
        assertFalse(updateFirstCalled.get(), "Idempotent recovery must not revoke session");
    }

    @Test
    @DisplayName("Verify stolen predecessor: grace-window retry from mismatched IP triggers immediate session revocation")
    void testPredecessorFromMismatchedIpRevokesSession() {
        String sessionFamilyId = "session-fam-003";
        String oldToken = sessionFamilyId + ".1.oldSecret123";
        String oldHash = refreshTokenService.hashToken(oldToken);

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("user-001");
        session.setPreviousRefreshTokenHash(oldHash);
        session.setCurrentRefreshTokenHash("newHash");
        session.setLastRotatedAt(Instant.now().minusMillis(2000)); // within 10s
        session.setLastRotatedIpAddress("192.168.1.100"); // Original IP
        session.setLastRotatedUserAgent("Mozilla/5.0");
        session.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        sessionStore.put(sessionFamilyId, session);

        // Attacker presents token from different IP: 10.0.0.1
        SecurityException ex = assertThrows(SecurityException.class, () ->
                refreshTokenService.rotateToken(oldToken, "10.0.0.1", "Mozilla/5.0")
        );
        assertTrue(ex.getMessage().contains("Compromised session token presented"));
        assertTrue(updateFirstCalled.get(), "Session must be revoked in MongoDB on client context mismatch");
    }

    @Test
    @DisplayName("Verify genuine ancient replay: token matching historical ring buffer revokes session family")
    void testGenuineAncientReplayRevokesSession() {
        String sessionFamilyId = "session-fam-004";
        String ancientToken = sessionFamilyId + ".1.ancientSecret123";
        String ancientHash = refreshTokenService.hashToken(ancientToken);

        List<String> history = new ArrayList<>();
        history.add(ancientHash); // In historical ring buffer

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("user-001");
        session.setCurrentSequence(5L);
        session.setCurrentRefreshTokenHash("currentHash5");
        session.setPreviousRefreshTokenHash("prevHash4");
        session.setHistoricalTokenHashes(history);
        session.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        sessionStore.put(sessionFamilyId, session);

        SecurityException ex = assertThrows(SecurityException.class, () ->
                refreshTokenService.rotateToken(ancientToken, "192.168.1.100", "Mozilla/5.0")
        );
        assertTrue(ex.getMessage().contains("Compromised ancient token presented"));
        assertTrue(updateFirstCalled.get(), "Session must be revoked in MongoDB on ancient token replay");
    }

    @Test
    @DisplayName("Verify Denial-of-Service defense: arbitrary invalid secret returns 401 and DOES NOT revoke active session")
    void testArbitrarySecretDoesNotRevokeActiveSession() {
        String sessionFamilyId = "session-fam-005";
        String fakeToken = sessionFamilyId + ".1.attackerGuessedSecret999";

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("user-001");
        session.setCurrentSequence(3L);
        session.setCurrentRefreshTokenHash("authenticHashCurrent");
        session.setPreviousRefreshTokenHash("authenticHashPrev");
        session.setHistoricalTokenHashes(List.of("ancientHash1", "ancientHash2"));
        session.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        sessionStore.put(sessionFamilyId, session);

        BadCredentialsException ex = assertThrows(BadCredentialsException.class, () ->
                refreshTokenService.rotateToken(fakeToken, "192.168.1.100", "Mozilla/5.0")
        );
        assertEquals("Invalid refresh token credentials", ex.getMessage());

        // CRITICAL CHECK: Verify session was NOT revoked in MongoDB!
        assertFalse(updateFirstCalled.get(), "Arbitrary fake secret must NOT trigger session revocation");
    }

    @Test
    @DisplayName("Verify logout security: authentic token revokes session in datastore")
    void testLogoutWithAuthenticTokenRevokesSession() {
        String sessionFamilyId = "session-fam-006";
        String genuineToken = sessionFamilyId + ".1.genuineSecret777";
        String genuineHash = refreshTokenService.hashToken(genuineToken);

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("user-001");
        session.setCurrentRefreshTokenHash(genuineHash);
        sessionStore.put(sessionFamilyId, session);

        refreshTokenService.revokeSessionByRawToken(genuineToken);

        assertTrue(updateFirstCalled.get(), "Presenting authentic token must successfully revoke the session");
    }

    @Test
    @DisplayName("Verify logout security: forged secret paired with known session ID DOES NOT revoke victim session")
    void testLogoutWithForgedSecretDoesNotRevokeSession() {
        String sessionFamilyId = "session-fam-007";
        String genuineToken = sessionFamilyId + ".1.authenticSecret888";
        String genuineHash = refreshTokenService.hashToken(genuineToken);

        UserSession session = new UserSession();
        session.setId(sessionFamilyId);
        session.setUserId("victim-user-001");
        session.setCurrentRefreshTokenHash(genuineHash);
        sessionStore.put(sessionFamilyId, session);

        // Attacker creates forged token with victim's sessionFamilyId but attacker's random secret
        String forgedToken = sessionFamilyId + ".1.attackerGuessedSecret999";
        refreshTokenService.revokeSessionByRawToken(forgedToken);

        assertFalse(updateFirstCalled.get(), "Forged token with non-matching secret must NOT revoke victim's session");
    }
}
