package com.exam.lifecycle.crypto.service;

import com.exam.lifecycle.crypto.dto.EncryptedDataResult;
import com.exam.lifecycle.crypto.exception.CryptoException;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Objects;

/**
 * High-security AES-256-GCM symmetric encryption and decryption service.
 * Provides confidentiality and authenticated integrity protection for examination question papers.
 */
@Service
public class AesCryptoService {

    private static final String AES_ALGORITHM = "AES";
    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int AES_KEY_SIZE = 256; // 256 bits
    public static final int GCM_IV_LENGTH_BYTES = 12; // 96 bits standard IV length for GCM
    public static final int GCM_TAG_LENGTH_BITS = 128; // 128 bits authentication tag

    private final SecureRandom secureRandom;

    public AesCryptoService() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generates a cryptographically secure 256-bit AES secret key.
     */
    public byte[] generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
            keyGen.init(AES_KEY_SIZE, secureRandom);
            SecretKey secretKey = keyGen.generateKey();
            return secretKey.getEncoded();
        } catch (NoSuchAlgorithmException e) {
            throw new CryptoException("AES key generation failed: algorithm not found", e);
        }
    }

    /**
     * Encrypts plaintext bytes (e.g. Question Paper PDF / text) using AES-256-GCM with a newly generated key.
     *
     * @param plaintext Question paper bytes to encrypt
     * @return EncryptedDataResult containing ciphertext, IV, and the generated 256-bit AES secret key
     */
    public EncryptedDataResult encrypt(byte[] plaintext) {
        byte[] keyBytes = generateKey();
        return encrypt(plaintext, keyBytes);
    }

    /**
     * Encrypts plaintext bytes using a specific AES secret key.
     *
     * @param plaintext Question paper bytes to encrypt
     * @param keyBytes 256-bit AES key
     * @return EncryptedDataResult containing ciphertext, IV, and key bytes
     */
    public EncryptedDataResult encrypt(byte[] plaintext, byte[] keyBytes) {
        Objects.requireNonNull(plaintext, "Plaintext must not be null");
        Objects.requireNonNull(keyBytes, "Key bytes must not be null");

        if (keyBytes.length != AES_KEY_SIZE / 8) {
            throw new CryptoException("Invalid AES key length. Expected 32 bytes (256 bits), got " + keyBytes.length);
        }

        try {
            byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            SecretKey secretKey = new SecretKeySpec(keyBytes, AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);
            byte[] ciphertext = cipher.doFinal(plaintext);

            return new EncryptedDataResult(ciphertext, iv, keyBytes);
        } catch (Exception e) {
            throw new CryptoException("AES-256-GCM encryption failed: " + e.getMessage(), e);
        }
    }

    /**
     * Decrypts AES-256-GCM ciphertext using the secret key and IV.
     * Verifies GCM authentication tag automatically.
     *
     * @param ciphertext Encrypted byte payload
     * @param iv Initialization vector
     * @param keyBytes 256-bit AES key
     * @return Reconstructed plaintext bytes
     */
    public byte[] decrypt(byte[] ciphertext, byte[] iv, byte[] keyBytes) {
        Objects.requireNonNull(ciphertext, "Ciphertext must not be null");
        Objects.requireNonNull(iv, "IV must not be null");
        Objects.requireNonNull(keyBytes, "Key bytes must not be null");

        if (keyBytes.length != AES_KEY_SIZE / 8) {
            throw new CryptoException("Invalid AES key length. Expected 32 bytes (256 bits)");
        }
        if (iv.length != GCM_IV_LENGTH_BYTES) {
            throw new CryptoException("Invalid IV length. Expected 12 bytes (96 bits)");
        }

        try {
            SecretKey secretKey = new SecretKeySpec(keyBytes, AES_ALGORITHM);
            Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv);

            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);
            return cipher.doFinal(ciphertext);
        } catch (Exception e) {
            throw new CryptoException("AES-256-GCM decryption failed (possible tampering or invalid key/IV): " + e.getMessage(), e);
        }
    }
}
