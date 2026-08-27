package com.exam.lifecycle.crypto;

import com.exam.lifecycle.crypto.dto.EncryptedDataResult;
import com.exam.lifecycle.crypto.dto.SecretShareDto;
import com.exam.lifecycle.crypto.exception.CryptoException;
import com.exam.lifecycle.crypto.service.AesCryptoService;
import com.exam.lifecycle.crypto.service.ShamirSecretSharingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShamirSecretSharingServiceTest {

    private AesCryptoService aesCryptoService;
    private ShamirSecretSharingService shamirService;

    @BeforeEach
    void setUp() {
        aesCryptoService = new AesCryptoService();
        shamirService = new ShamirSecretSharingService();
    }

    @Test
    @DisplayName("Should split a 256-bit AES key into (3, 5) shares and reconstruct with exactly 3 shares")
    void testSplitAndReconstructExactThreshold() {
        byte[] originalSecretKey = aesCryptoService.generateKey();
        int threshold = 3;
        int totalShares = 5;

        List<SecretShareDto> shares = shamirService.splitSecret(originalSecretKey, threshold, totalShares);

        assertEquals(5, shares.size(), "Should generate 5 shares");

        // Take exact threshold shares: Share 1, Share 2, Share 3
        List<SecretShareDto> kShares = shares.subList(0, 3);

        byte[] reconstructedKey = shamirService.reconstructSecret(kShares, threshold);

        assertArrayEquals(originalSecretKey, reconstructedKey, "Reconstructed AES key must match original key");
    }

    @Test
    @DisplayName("Should reconstruct secret key with any arbitrary subset of k shares out of n")
    void testReconstructAnyCombinationOfKShares() {
        byte[] originalSecretKey = aesCryptoService.generateKey();
        int threshold = 3;
        int totalShares = 5;

        List<SecretShareDto> shares = shamirService.splitSecret(originalSecretKey, threshold, totalShares);

        // Test combination A: shares 1, 3, 5
        List<SecretShareDto> comboA = List.of(shares.get(0), shares.get(2), shares.get(4));
        byte[] keyA = shamirService.reconstructSecret(comboA, threshold);
        assertArrayEquals(originalSecretKey, keyA);

        // Test combination B: shares 2, 4, 5
        List<SecretShareDto> comboB = List.of(shares.get(1), shares.get(3), shares.get(4));
        byte[] keyB = shamirService.reconstructSecret(comboB, threshold);
        assertArrayEquals(originalSecretKey, keyB);
    }

    @Test
    @DisplayName("Should throw CryptoException when fewer than k shares are provided")
    void testInsufficientSharesFails() {
        byte[] originalSecretKey = aesCryptoService.generateKey();
        int threshold = 3;
        int totalShares = 5;

        List<SecretShareDto> shares = shamirService.splitSecret(originalSecretKey, threshold, totalShares);

        // Only 2 shares provided when k = 3
        List<SecretShareDto> insufficientShares = shares.subList(0, 2);

        assertThrows(CryptoException.class, () ->
                shamirService.reconstructSecret(insufficientShares, threshold)
        );
    }

    @Test
    @DisplayName("End-to-End Cryptographic Flow: Encrypt paper -> Split AES key -> Reconstruct key with k shares -> Decrypt paper")
    void testEndToEndCryptographicLifecycle() {
        String examPaperContent = "FINAL EXAMINATION 2026\nSubject: Cryptography & Network Security\nDuration: 3 Hours";
        byte[] plaintext = examPaperContent.getBytes(StandardCharsets.UTF_8);

        // 1. Encrypt examination paper with AES-256-GCM
        EncryptedDataResult encryptionResult = aesCryptoService.encrypt(plaintext);
        byte[] aesKey = encryptionResult.getSecretKeyBytes();

        // 2. Split AES key using Shamir's Secret Sharing (k=3, n=5)
        int threshold = 3;
        int totalShares = 5;
        List<SecretShareDto> shares = shamirService.splitSecret(aesKey, threshold, totalShares);

        // 3. Simulate 3 distinct administrators providing their shares (Shares #2, #3, #4)
        List<SecretShareDto> adminShares = List.of(shares.get(1), shares.get(2), shares.get(3));

        // 4. Reconstruct AES key from threshold shares
        byte[] reconstructedAesKey = shamirService.reconstructSecret(adminShares, threshold);
        assertArrayEquals(aesKey, reconstructedAesKey);

        // 5. Decrypt encrypted paper using reconstructed AES key and original IV
        byte[] decryptedPaperBytes = aesCryptoService.decrypt(
                encryptionResult.getCiphertext(),
                encryptionResult.getIv(),
                reconstructedAesKey
        );

        String decryptedContent = new String(decryptedPaperBytes, StandardCharsets.UTF_8);
        assertEquals(examPaperContent, decryptedContent, "Decrypted content must match original exam paper");
    }

    @Test
    @DisplayName("Should throw CryptoException if duplicate share indices are submitted")
    void testDuplicateShareIndicesThrows() {
        byte[] originalSecretKey = aesCryptoService.generateKey();
        List<SecretShareDto> shares = shamirService.splitSecret(originalSecretKey, 3, 5);

        // Duplicate share #1 twice
        List<SecretShareDto> duplicates = List.of(shares.get(0), shares.get(0), shares.get(1));

        assertThrows(CryptoException.class, () ->
                shamirService.reconstructSecret(duplicates, 3)
        );
    }
}
