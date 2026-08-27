package com.exam.lifecycle.crypto.service;

import com.exam.lifecycle.crypto.dto.SecretShareDto;
import com.exam.lifecycle.crypto.exception.CryptoException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.*;

/**
 * Implementation of Shamir's Secret Sharing scheme over Galois Field GF(256).
 * Splits arbitrary secret byte arrays (e.g. 256-bit AES symmetric keys) into n shares
 * such that any k shares can reconstruct the secret, while k-1 or fewer shares yield no information.
 */
@Service
public class ShamirSecretSharingService {

    private final SecureRandom secureRandom;

    public ShamirSecretSharingService() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Splits a secret byte array into n shares with a threshold of k required shares.
     *
     * @param secret Secret byte array (e.g. 32-byte AES-256 key)
     * @param threshold Minimum number of shares k required for reconstruction (1 <= k <= n)
     * @param totalShares Total number of shares n to generate (k <= n <= 254)
     * @return List of n SecretShareDto objects
     */
    public List<SecretShareDto> splitSecret(byte[] secret, int threshold, int totalShares) {
        Objects.requireNonNull(secret, "Secret must not be null");
        if (secret.length == 0) {
            throw new CryptoException("Secret byte array must not be empty");
        }
        if (threshold <= 0) {
            throw new CryptoException("Threshold k must be greater than 0");
        }
        if (totalShares < threshold) {
            throw new CryptoException("Total shares n (" + totalShares + ") must be greater than or equal to threshold k (" + threshold + ")");
        }
        if (totalShares > 254) {
            throw new CryptoException("Total shares n (" + totalShares + ") exceeds maximum limit (254) for GF(256)");
        }

        int secretLength = secret.length;
        byte[][] shareValues = new byte[totalShares][secretLength];

        // For each byte in the secret, construct a random polynomial of degree (threshold - 1)
        for (int byteIdx = 0; byteIdx < secretLength; byteIdx++) {
            byte[] coeff = new byte[threshold];
            coeff[0] = secret[byteIdx]; // a0 is the secret byte

            // Generate random coefficients a1, a2, ..., a_{k-1}
            for (int c = 1; c < threshold; c++) {
                coeff[c] = (byte) secureRandom.nextInt(256);
            }

            // Evaluate polynomial f(x) for each x in [1, totalShares]
            for (int shareIdx = 1; shareIdx <= totalShares; shareIdx++) {
                byte x = (byte) shareIdx;
                shareValues[shareIdx - 1][byteIdx] = GaloisField256.evalPolynomial(coeff, x);
            }
        }

        // Package into SecretShareDto list
        List<SecretShareDto> shares = new ArrayList<>(totalShares);
        for (int i = 1; i <= totalShares; i++) {
            shares.add(new SecretShareDto(i, shareValues[i - 1], threshold, totalShares));
        }

        return shares;
    }

    /**
     * Reconstructs the secret byte array using a collection of shares.
     *
     * @param shares Collection of SecretShareDto shares (must contain at least k valid shares)
     * @param threshold Expected threshold k
     * @return Reconstructed secret byte array
     */
    public byte[] reconstructSecret(List<SecretShareDto> shares, int threshold) {
        Objects.requireNonNull(shares, "Shares list must not be null");

        if (shares.size() < threshold) {
            throw new CryptoException("Insufficient shares provided. Required threshold k=" + threshold + ", but only " + shares.size() + " provided");
        }

        // Deduplicate shares based on share index x
        Map<Integer, SecretShareDto> distinctShares = new HashMap<>();
        for (SecretShareDto share : shares) {
            if (share == null) continue;
            if (distinctShares.containsKey(share.getShareIndex())) {
                throw new CryptoException("Duplicate share index detected: x=" + share.getShareIndex());
            }
            distinctShares.put(share.getShareIndex(), share);
        }

        if (distinctShares.size() < threshold) {
            throw new CryptoException("Insufficient distinct shares provided for threshold k=" + threshold);
        }

        // Take the first threshold distinct shares
        List<SecretShareDto> selectedShares = new ArrayList<>(distinctShares.values()).subList(0, threshold);

        int secretLength = selectedShares.get(0).getShareValue().length;

        // Verify all selected shares have matching length
        for (SecretShareDto share : selectedShares) {
            if (share.getShareValue().length != secretLength) {
                throw new CryptoException("Inconsistent share length detected among provided shares");
            }
        }

        byte[] xValues = new byte[threshold];
        byte[][] yValues = new byte[threshold][secretLength];

        for (int i = 0; i < threshold; i++) {
            SecretShareDto s = selectedShares.get(i);
            xValues[i] = (byte) s.getShareIndex();
            yValues[i] = s.getShareValue();
        }

        byte[] reconstructedSecret = new byte[secretLength];

        // Reconstruct byte-by-byte using Lagrange interpolation at x = 0
        for (int byteIdx = 0; byteIdx < secretLength; byteIdx++) {
            byte[] yForByte = new byte[threshold];
            for (int i = 0; i < threshold; i++) {
                yForByte[i] = yValues[i][byteIdx];
            }
            reconstructedSecret[byteIdx] = GaloisField256.interpolateAtZero(xValues, yForByte);
        }

        return reconstructedSecret;
    }
}
