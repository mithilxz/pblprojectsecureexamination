package com.exam.lifecycle.crypto;

import com.exam.lifecycle.crypto.dto.EncryptedDataResult;
import com.exam.lifecycle.crypto.exception.CryptoException;
import com.exam.lifecycle.crypto.service.AesCryptoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class AesCryptoServiceTest {

    private AesCryptoService aesCryptoService;

    @BeforeEach
    void setUp() {
        aesCryptoService = new AesCryptoService();
    }

    @Test
    @DisplayName("Should successfully encrypt and decrypt question paper bytes using AES-256-GCM")
    void testEncryptAndDecryptSuccess() {
        String originalPaperText = "CONFIDENTIAL EXAMINATION QUESTION PAPER - 22CSE71\nQ1: Explain Shamir Secret Sharing algorithm in detail.";
        byte[] plaintext = originalPaperText.getBytes(StandardCharsets.UTF_8);

        EncryptedDataResult result = aesCryptoService.encrypt(plaintext);

        assertNotNull(result);
        assertNotNull(result.getCiphertext());
        assertNotNull(result.getIv());
        assertNotNull(result.getSecretKeyBytes());
        assertEquals(32, result.getSecretKeyBytes().length, "Secret key must be 256 bits (32 bytes)");
        assertEquals(12, result.getIv().length, "GCM IV must be 96 bits (12 bytes)");

        // Ciphertext should not match original plaintext
        assertFalse(Arrays.equals(plaintext, result.getCiphertext()));

        // Decrypt
        byte[] decryptedBytes = aesCryptoService.decrypt(
                result.getCiphertext(),
                result.getIv(),
                result.getSecretKeyBytes()
        );

        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
        assertEquals(originalPaperText, decryptedText);
    }

    @Test
    @DisplayName("Should generate unique IVs for consecutive encryptions of identical plaintext")
    void testUniqueIvs() {
        byte[] plaintext = "Same Question Paper Content".getBytes(StandardCharsets.UTF_8);

        EncryptedDataResult result1 = aesCryptoService.encrypt(plaintext);
        EncryptedDataResult result2 = aesCryptoService.encrypt(plaintext);

        assertFalse(Arrays.equals(result1.getIv(), result2.getIv()), "Each encryption must use a new random IV");
        assertFalse(Arrays.equals(result1.getCiphertext(), result2.getCiphertext()), "Ciphertexts must differ due to unique IVs");
    }

    @Test
    @DisplayName("Should throw CryptoException when ciphertext is tampered with (GCM authentication check)")
    void testTamperedCiphertextFails() {
        byte[] plaintext = "Top Secret Exam Questions".getBytes(StandardCharsets.UTF_8);
        EncryptedDataResult result = aesCryptoService.encrypt(plaintext);

        byte[] tamperedCiphertext = result.getCiphertext();
        tamperedCiphertext[0] ^= 0xFF; // Flip bits in ciphertext

        assertThrows(CryptoException.class, () ->
                aesCryptoService.decrypt(tamperedCiphertext, result.getIv(), result.getSecretKeyBytes())
        );
    }

    @Test
    @DisplayName("Should throw CryptoException when invalid key size is provided")
    void testInvalidKeySizeThrows() {
        byte[] plaintext = "Exam Paper".getBytes(StandardCharsets.UTF_8);
        byte[] invalidKey = new byte[16]; // 128-bit key instead of 256-bit

        assertThrows(CryptoException.class, () -> aesCryptoService.encrypt(plaintext, invalidKey));
    }
}
