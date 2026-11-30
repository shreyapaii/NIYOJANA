package com.niyojana.security.crypto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AES-256-GCM Symmetric Authenticated Encryption Service.
 * 
 * Cryptographic specification:
 * - Transformation: AES/GCM/NoPadding (NIST SP 800-38D)
 * - Key length: 256 bits (32 bytes)
 * - Nonce (IV): 96 bits (12 bytes) uniquely generated per encryption via SecureRandom
 * - Authentication tag: 128 bits (16 bytes) verified on read
 * - AAD: sessionFamilyId cryptographically bound to ciphertext
 * - Envelope: keyId:Base64(IV):Base64(Ciphertext+Tag)
 */
@Service
public class TokenEncryptionService {

    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH_BYTES = 12; // 96 bits
    private static final int GCM_TAG_LENGTH_BITS = 128; // 128 bits
    private static final String DEFAULT_KEY_ID = "v1";

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, SecretKey> keyRegistry = new ConcurrentHashMap<>();
    private final String activeKeyId;

    public TokenEncryptionService(
            @Value("${security.encryption.key:}") String configuredKey,
            @Value("${security.encryption.active-key-id:v1}") String activeKeyId) {
        this.activeKeyId = activeKeyId != null && !activeKeyId.isBlank() ? activeKeyId : DEFAULT_KEY_ID;

        byte[] keyBytes;
        if (configuredKey != null && !configuredKey.isBlank()) {
            keyBytes = parseKey(configuredKey);
        } else {
            // Safe fallback 256-bit key for local development and testing
            keyBytes = "NiyojanaSchedulingSystem2026AES!".getBytes(StandardCharsets.UTF_8);
        }

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException("Encryption key must be exactly 256 bits (32 bytes), received: " + keyBytes.length + " bytes");
        }

        SecretKey masterKey = new SecretKeySpec(keyBytes, "AES");
        this.keyRegistry.put(this.activeKeyId, masterKey);
    }

    private byte[] parseKey(String keyStr) {
        try {
            byte[] decoded = Base64.getDecoder().decode(keyStr);
            if (decoded.length == 32) {
                return decoded;
            }
        } catch (IllegalArgumentException ignored) {
            // Not Base64, try UTF-8 bytes directly
        }
        return keyStr.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Encrypts plaintext using AES-256-GCM with session-bound AAD.
     * 
     * @param plaintext raw plaintext string to encrypt
     * @param sessionFamilyId session family UUID bound as Additional Authenticated Data (AAD)
     * @return envelope string in format keyId:Base64(IV):Base64(Ciphertext+Tag)
     */
    public String encrypt(String plaintext, String sessionFamilyId) {
        if (plaintext == null || plaintext.isBlank()) {
            throw new IllegalArgumentException("Plaintext cannot be empty");
        }
        if (sessionFamilyId == null || sessionFamilyId.isBlank()) {
            throw new IllegalArgumentException("sessionFamilyId is mandatory for AAD context binding");
        }

        try {
            SecretKey key = keyRegistry.get(activeKeyId);
            if (key == null) {
                throw new IllegalStateException("Active encryption key not registered: " + activeKeyId);
            }

            // 1. Generate unique 96-bit nonce
            byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            // 2. Initialize cipher with 128-bit authentication tag length
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);

            // 3. Cryptographically bind sessionFamilyId as AAD
            cipher.updateAAD(sessionFamilyId.getBytes(StandardCharsets.UTF_8));

            // 4. Encrypt and produce ciphertext with attached tag
            byte[] ciphertextWithTag = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            // 5. Build envelope
            String base64Iv = Base64.getUrlEncoder().withoutPadding().encodeToString(iv);
            String base64Ciphertext = Base64.getUrlEncoder().withoutPadding().encodeToString(ciphertextWithTag);

            return activeKeyId + ":" + base64Iv + ":" + base64Ciphertext;
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt token payload: " + e.getMessage(), e);
        }
    }

    /**
     * Decrypts envelope using AES-256-GCM, verifying authentication tag and session-bound AAD.
     * 
     * @param envelope envelope string in format keyId:Base64(IV):Base64(Ciphertext+Tag)
     * @param sessionFamilyId session family UUID bound as Additional Authenticated Data (AAD)
     * @return decrypted plaintext string
     */
    public String decrypt(String envelope, String sessionFamilyId) {
        if (envelope == null || envelope.isBlank()) {
            throw new IllegalArgumentException("Envelope cannot be empty");
        }
        if (sessionFamilyId == null || sessionFamilyId.isBlank()) {
            throw new IllegalArgumentException("sessionFamilyId is mandatory for AAD verification");
        }

        String[] parts = envelope.split(":");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Malformed ciphertext envelope format. Expected keyId:iv:ciphertext");
        }

        String keyId = parts[0];
        String base64Iv = parts[1];
        String base64Ciphertext = parts[2];

        try {
            SecretKey key = keyRegistry.get(keyId);
            if (key == null) {
                throw new IllegalStateException("Decryption key not recognized: " + keyId);
            }

            byte[] iv = Base64.getUrlDecoder().decode(base64Iv);
            byte[] ciphertextWithTag = Base64.getUrlDecoder().decode(base64Ciphertext);

            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);

            // Verify AAD matches original session
            cipher.updateAAD(sessionFamilyId.getBytes(StandardCharsets.UTF_8));

            byte[] plaintextBytes = cipher.doFinal(ciphertextWithTag);
            return new String(plaintextBytes, StandardCharsets.UTF_8);
        } catch (javax.crypto.AEADBadTagException e) {
            throw new SecurityException("Cryptographic verification failed: ciphertext or AAD has been tampered with or transplanted", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt token payload: " + e.getMessage(), e);
        }
    }

    public void registerKey(String keyId, SecretKey key) {
        this.keyRegistry.put(keyId, key);
    }
}
