package com.niyojana;

import com.niyojana.security.crypto.TokenEncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenEncryptionServiceTests {

    private TokenEncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        encryptionService = new TokenEncryptionService(null, "v1");
    }

    @Test
    @DisplayName("Verify encryption and decryption round-trip restores exact plaintext")
    void testEncryptDecryptRoundTrip() {
        String plaintext = "my-sample-refresh-token-secret-1234567890";
        String sessionFamilyId = "session-uuid-1111";

        String envelope = encryptionService.encrypt(plaintext, sessionFamilyId);
        assertNotNull(envelope);
        assertTrue(envelope.startsWith("v1:"), "Envelope must start with keyId v1");

        String decrypted = encryptionService.decrypt(envelope, sessionFamilyId);
        assertEquals(plaintext, decrypted, "Decrypted text must match original plaintext");
    }

    @Test
    @DisplayName("Verify unique 96-bit nonce: two encryptions of identical plaintext produce distinct ciphertexts")
    void testUniqueNoncePerEncryption() {
        String plaintext = "identical-secret";
        String sessionFamilyId = "session-uuid-2222";

        String envelope1 = encryptionService.encrypt(plaintext, sessionFamilyId);
        String envelope2 = encryptionService.encrypt(plaintext, sessionFamilyId);

        assertNotEquals(envelope1, envelope2, "Two encryptions must use fresh nonces producing distinct envelopes");

        // Decrypt both to ensure both are valid
        assertEquals(plaintext, encryptionService.decrypt(envelope1, sessionFamilyId));
        assertEquals(plaintext, encryptionService.decrypt(envelope2, sessionFamilyId));
    }

    @Test
    @DisplayName("Verify session-bound AAD: decrypting with mismatched sessionFamilyId throws SecurityException")
    void testSessionBoundAadVerification() {
        String plaintext = "sensitive-token";
        String originalSessionId = "session-original-3333";
        String attackerSessionId = "session-attacker-4444";

        String envelope = encryptionService.encrypt(plaintext, originalSessionId);

        SecurityException ex = assertThrows(SecurityException.class, () ->
                encryptionService.decrypt(envelope, attackerSessionId)
        );
        assertTrue(ex.getMessage().contains("Cryptographic verification failed"),
                "Mismatched AAD must fail authentication tag verification");
    }

    @Test
    @DisplayName("Verify 128-bit authentication tag detects tampering of ciphertext payload")
    void testCiphertextTamperingDetected() {
        String plaintext = "unaltered-payload";
        String sessionFamilyId = "session-uuid-5555";

        String envelope = encryptionService.encrypt(plaintext, sessionFamilyId);
        String[] parts = envelope.split(":");

        // Tamper with one character of the base64 ciphertext
        String tamperedCiphertext = parts[2].substring(0, parts[2].length() - 2) + "==";
        String tamperedEnvelope = parts[0] + ":" + parts[1] + ":" + tamperedCiphertext;

        assertThrows(SecurityException.class, () ->
                encryptionService.decrypt(tamperedEnvelope, sessionFamilyId)
        );
    }
}
