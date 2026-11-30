package com.niyojana.security.service;

import com.niyojana.engine.datamgmt.document.User;
import com.niyojana.engine.datamgmt.document.UserSession;
import com.niyojana.engine.datamgmt.repository.UserSessionRepository;
import com.niyojana.security.crypto.TokenEncryptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Refresh-Token Lifecycle & Session Management Service.
 * 
 * Provides:
 * - Single-document atomic token rotation via MongoDB findOneAndUpdate.
 * - Idempotent recovery within 10-second grace window for concurrent requests.
 * - Client context affinity validation (IP and User-Agent) during grace window.
 * - Bounded historical ring buffer for genuine ancient replay detection.
 * - Denial-of-Service defense: arbitrary invalid secrets paired with known family IDs
 *   return HTTP 401 without revoking active sessions.
 * - Zero plaintext refresh tokens stored in MongoDB.
 */
@Service
public class RefreshTokenService {

    public static final long REFRESH_TOKEN_VALIDITY_DAYS = 7L;
    public static final long GRACE_PERIOD_MILLIS = 10_000L; // 10 seconds
    private static final int MAX_HISTORICAL_HASHES = 10;

    private final UserSessionRepository sessionRepository;
    private final MongoOperations mongoOperations;
    private final TokenEncryptionService encryptionService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public RefreshTokenService(
            UserSessionRepository sessionRepository,
            MongoOperations mongoOperations,
            TokenEncryptionService encryptionService) {
        this.sessionRepository = sessionRepository;
        this.mongoOperations = mongoOperations;
        this.encryptionService = encryptionService;
    }

    /**
     * Creates a new user session family and issues the initial refresh token.
     */
    public SessionTokenResult createSession(User user, String ipAddress, String userAgent) {
        String sessionFamilyId = UUID.randomUUID().toString();
        long sequence = 1L;
        String secret = generateRandomSecret();

        String rawRefreshToken = buildRawToken(sessionFamilyId, sequence, secret);
        String tokenHash = hashToken(rawRefreshToken);
        String encryptedToken = encryptionService.encrypt(rawRefreshToken, sessionFamilyId);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(REFRESH_TOKEN_VALIDITY_DAYS, ChronoUnit.DAYS);

        UserSession session = new UserSession(
                sessionFamilyId,
                user.getId(),
                user.getInstitutionId(),
                tokenHash,
                encryptedToken,
                sanitizeClientContext(ipAddress),
                sanitizeClientContext(userAgent),
                expiresAt
        );

        sessionRepository.save(session);
        return new SessionTokenResult(rawRefreshToken, sessionFamilyId, expiresAt);
    }

    /**
     * Atomically rotates a refresh token, enforcing grace windows and replay detection.
     */
    public RotationResult rotateToken(String rawRefreshToken, String ipAddress, String userAgent) {
        TokenParts parts = parseRawToken(rawRefreshToken);
        String presentedHash = hashToken(rawRefreshToken);
        Instant now = Instant.now();

        // 1. Fetch session family document
        Optional<UserSession> sessionOpt = sessionRepository.findById(parts.sessionFamilyId());
        if (sessionOpt.isEmpty()) {
            throw new BadCredentialsException("Invalid or non-existent refresh token session");
        }

        UserSession session = sessionOpt.get();

        if (session.isRevoked()) {
            throw new BadCredentialsException("Refresh token session has been revoked: " + session.getRevocationReason());
        }

        if (session.getExpiresAt() != null && session.getExpiresAt().isBefore(now)) {
            throw new BadCredentialsException("Refresh token session has expired");
        }

        String safeIp = sanitizeClientContext(ipAddress);
        String safeUa = sanitizeClientContext(userAgent);

        // 2. Evaluate Token Hash
        // CASE 1: Primary Happy Path (Active Token Match)
        if (presentedHash.equals(session.getCurrentRefreshTokenHash())) {
            long nextSeq = session.getCurrentSequence() + 1;
            String newSecret = generateRandomSecret();
            String newRawToken = buildRawToken(session.getId(), nextSeq, newSecret);
            String newHash = hashToken(newRawToken);
            String newEncrypted = encryptionService.encrypt(newRawToken, session.getId());
            Instant newExpiresAt = now.plus(REFRESH_TOKEN_VALIDITY_DAYS, ChronoUnit.DAYS);

            // Atomic findOneAndUpdate
            Query query = new Query(Criteria.where("_id").is(session.getId())
                    .and("currentRefreshTokenHash").is(presentedHash)
                    .and("revoked").is(false));

            Update update = new Update()
                    .set("previousRefreshTokenHash", presentedHash)
                    .set("currentRefreshTokenHash", newHash)
                    .set("currentSequence", nextSeq)
                    .set("encryptedCurrentRefreshToken", newEncrypted)
                    .set("lastRotatedAt", now)
                    .set("lastRotatedIpAddress", safeIp)
                    .set("lastRotatedUserAgent", safeUa)
                    .set("expiresAt", newExpiresAt)
                    .push("historicalTokenHashes").slice(-MAX_HISTORICAL_HASHES).each(presentedHash);

            FindAndModifyOptions options = FindAndModifyOptions.options().returnNew(true);
            UserSession updated = mongoOperations.findAndModify(query, update, options, UserSession.class, "user_sessions");

            if (updated != null) {
                return RotationResult.success(newRawToken, updated.getUserId(), updated.getInstitutionId());
            }

            // Race condition: another thread won atomic rotation just before us, reload session
            session = sessionRepository.findById(parts.sessionFamilyId())
                    .orElseThrow(() -> new BadCredentialsException("Session disappeared during concurrent rotation"));
        }

        // CASE 2: Immediate Predecessor (Grace Window or Replay)
        if (presentedHash.equals(session.getPreviousRefreshTokenHash())) {
            long elapsedMillis = session.getLastRotatedAt() != null
                    ? Duration.between(session.getLastRotatedAt(), now).toMillis()
                    : Long.MAX_VALUE;

            boolean ipMatches = safeIp.equals(session.getLastRotatedIpAddress());
            boolean uaMatches = safeUa.equals(session.getLastRotatedUserAgent());

            if (elapsedMillis <= GRACE_PERIOD_MILLIS && ipMatches && uaMatches && !session.isRevoked()) {
                // Legitimate concurrent frontend request: return active successor safely
                String activeRawToken = encryptionService.decrypt(
                        session.getEncryptedCurrentRefreshToken(), session.getId());
                return RotationResult.idempotentRecovery(activeRawToken, session.getUserId(), session.getInstitutionId());
            }

            // Outside grace window OR mismatched client context: Token compromised!
            revokeSessionById(session.getId(), "Compromised predecessor token presented (elapsed=" + elapsedMillis + "ms, ipMatch=" + ipMatches + ", uaMatch=" + uaMatches + ")");
            throw new SecurityException("Compromised session token presented. Session terminated.");
        }

        // CASE 3: Genuine Ancient Replay
        List<String> history = session.getHistoricalTokenHashes();
        if (history != null && history.contains(presentedHash)) {
            // Proven: Token was genuinely issued for this session in the past, but is now retired
            revokeSessionById(session.getId(), "Genuine ancient token replay detected");
            throw new SecurityException("Compromised ancient token presented. Session terminated.");
        }

        // CASE 4: Arbitrary / Unknown Secret (Denial of Service Defense)
        // Token format matches and session family exists, but secret is fictitious
        // DO NOT revoke session! Return HTTP 401
        throw new BadCredentialsException("Invalid refresh token credentials");
    }

    /**
     * Revokes a session family using the presented raw refresh token,
     * strictly verifying that the token genuinely belongs to the session (current, predecessor, or historical).
     */
    public void revokeSessionByRawToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        try {
            TokenParts parts = parseRawToken(rawRefreshToken);
            String presentedHash = hashToken(rawRefreshToken);

            Optional<UserSession> sessionOpt = sessionRepository.findById(parts.sessionFamilyId());
            if (sessionOpt.isPresent()) {
                UserSession session = sessionOpt.get();
                boolean isCurrent = presentedHash.equals(session.getCurrentRefreshTokenHash());
                boolean isPrevious = presentedHash.equals(session.getPreviousRefreshTokenHash());
                boolean isHistorical = session.getHistoricalTokenHashes() != null
                        && session.getHistoricalTokenHashes().contains(presentedHash);

                if (isCurrent || isPrevious || isHistorical) {
                    revokeSessionById(parts.sessionFamilyId(), "User logout");
                }
            }
        } catch (Exception ignored) {
            // Safe handling: if token is malformed, no session to revoke
        }
    }

    /**
     * Revokes a session family by session ID.
     */
    public void revokeSessionById(String sessionFamilyId, String reason) {
        Query query = new Query(Criteria.where("_id").is(sessionFamilyId));
        Update update = new Update()
                .set("revoked", true)
                .set("revokedAt", Instant.now())
                .set("revocationReason", reason);
        mongoOperations.updateFirst(query, update, UserSession.class);
    }

    /**
     * Revokes all active sessions for a user (e.g. on password change or account suspension).
     */
    public void revokeAllUserSessions(String userId, String reason) {
        Query query = new Query(Criteria.where("userId").is(userId).and("revoked").is(false));
        Update update = new Update()
                .set("revoked", true)
                .set("revokedAt", Instant.now())
                .set("revocationReason", reason);
        mongoOperations.updateMulti(query, update, UserSession.class);
    }

    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }

    private String generateRandomSecret() {
        byte[] bytes = new byte[32]; // 256 bits of entropy
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String buildRawToken(String sessionFamilyId, long sequence, String secret) {
        return sessionFamilyId + "." + sequence + "." + secret;
    }

    public TokenParts parseRawToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is missing or empty");
        }
        String[] parts = rawToken.split("\\.");
        if (parts.length != 3) {
            throw new BadCredentialsException("Malformed refresh token format");
        }
        try {
            long seq = Long.parseLong(parts[1]);
            return new TokenParts(parts[0], seq, parts[2]);
        } catch (NumberFormatException e) {
            throw new BadCredentialsException("Invalid sequence number in refresh token");
        }
    }

    private String sanitizeClientContext(String value) {
        if (value == null || value.isBlank()) {
            return "UNKNOWN";
        }
        return value.trim();
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public record SessionTokenResult(String rawRefreshToken, String sessionFamilyId, Instant expiresAt) {}

    public record RotationResult(String rawRefreshToken, String userId, String institutionId, boolean isIdempotentRecovery) {
        public static RotationResult success(String token, String userId, String institutionId) {
            return new RotationResult(token, userId, institutionId, false);
        }
        public static RotationResult idempotentRecovery(String token, String userId, String institutionId) {
            return new RotationResult(token, userId, institutionId, true);
        }
    }

    public record TokenParts(String sessionFamilyId, long sequence, String secret) {}
}
