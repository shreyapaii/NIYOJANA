package com.niyojana.engine.datamgmt.document;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * User Session Family Document for Refresh-Token Lifecycle Management.
 * 
 * Supports:
 * - Single-document ACID atomic rotation via findOneAndUpdate.
 * - Idempotent replay handling within a 10-second grace window without storing plaintext tokens.
 * - Bounded historical ring-buffer (max 10 entries) for genuine ancient replay detection.
 * - Client context affinity verification (IP & User-Agent) during grace window.
 * - TTL-driven automatic expiration.
 */
@Document(collection = "user_sessions")
@CompoundIndexes({
        @CompoundIndex(name = "user_session_token_idx", def = "{'currentRefreshTokenHash': 1}"),
        @CompoundIndex(name = "user_session_prev_token_idx", def = "{'previousRefreshTokenHash': 1}"),
        @CompoundIndex(name = "user_session_family_idx", def = "{'userId': 1, 'revoked': 1}")
})
public class UserSession {

    @Id
    private String id; // Session Family UUID

    private String userId;
    private String institutionId;

    private long currentSequence = 1L;

    private String currentRefreshTokenHash;
    private String previousRefreshTokenHash;
    private Instant lastRotatedAt;

    // Bounded FIFO ring buffer of up to 10 historically rotated token hashes
    private List<String> historicalTokenHashes = new ArrayList<>();

    // AES-256-GCM encrypted active token payload for idempotent recovery
    private String encryptedCurrentRefreshToken;

    // Client context affinity captured during rotation for grace-window validation
    private String lastRotatedIpAddress;
    private String lastRotatedUserAgent;

    @Indexed(expireAfterSeconds = 0)
    private Instant expiresAt; // 7 days from last rotation

    private boolean revoked = false;
    private String revocationReason;
    private Instant revokedAt;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public UserSession() {
    }

    public UserSession(String id, String userId, String institutionId, String currentRefreshTokenHash,
                       String encryptedCurrentRefreshToken, String ipAddress, String userAgent, Instant expiresAt) {
        this.id = id;
        this.userId = userId;
        this.institutionId = institutionId;
        this.currentRefreshTokenHash = currentRefreshTokenHash;
        this.encryptedCurrentRefreshToken = encryptedCurrentRefreshToken;
        this.lastRotatedIpAddress = ipAddress;
        this.lastRotatedUserAgent = userAgent;
        this.lastRotatedAt = Instant.now();
        this.expiresAt = expiresAt;
        this.currentSequence = 1L;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(String institutionId) {
        this.institutionId = institutionId;
    }

    public long getCurrentSequence() {
        return currentSequence;
    }

    public void setCurrentSequence(long currentSequence) {
        this.currentSequence = currentSequence;
    }

    public String getCurrentRefreshTokenHash() {
        return currentRefreshTokenHash;
    }

    public void setCurrentRefreshTokenHash(String currentRefreshTokenHash) {
        this.currentRefreshTokenHash = currentRefreshTokenHash;
    }

    public String getPreviousRefreshTokenHash() {
        return previousRefreshTokenHash;
    }

    public void setPreviousRefreshTokenHash(String previousRefreshTokenHash) {
        this.previousRefreshTokenHash = previousRefreshTokenHash;
    }

    public Instant getLastRotatedAt() {
        return lastRotatedAt;
    }

    public void setLastRotatedAt(Instant lastRotatedAt) {
        this.lastRotatedAt = lastRotatedAt;
    }

    public List<String> getHistoricalTokenHashes() {
        return historicalTokenHashes;
    }

    public void setHistoricalTokenHashes(List<String> historicalTokenHashes) {
        this.historicalTokenHashes = historicalTokenHashes;
    }

    public String getEncryptedCurrentRefreshToken() {
        return encryptedCurrentRefreshToken;
    }

    public void setEncryptedCurrentRefreshToken(String encryptedCurrentRefreshToken) {
        this.encryptedCurrentRefreshToken = encryptedCurrentRefreshToken;
    }

    public String getLastRotatedIpAddress() {
        return lastRotatedIpAddress;
    }

    public void setLastRotatedIpAddress(String lastRotatedIpAddress) {
        this.lastRotatedIpAddress = lastRotatedIpAddress;
    }

    public String getLastRotatedUserAgent() {
        return lastRotatedUserAgent;
    }

    public void setLastRotatedUserAgent(String lastRotatedUserAgent) {
        this.lastRotatedUserAgent = lastRotatedUserAgent;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public String getRevocationReason() {
        return revocationReason;
    }

    public void setRevocationReason(String revocationReason) {
        this.revocationReason = revocationReason;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
