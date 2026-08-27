package com.exam.lifecycle.crypto.dto;

import java.util.Arrays;
import java.util.Objects;

/**
 * Data transfer object encapsulating the results of an AES-256-GCM encryption operation.
 */
public class EncryptedDataResult {

    private final byte[] ciphertext;
    private final byte[] iv;
    private final byte[] secretKeyBytes;

    public EncryptedDataResult(byte[] ciphertext, byte[] iv, byte[] secretKeyBytes) {
        this.ciphertext = Objects.requireNonNull(ciphertext, "Ciphertext must not be null").clone();
        this.iv = Objects.requireNonNull(iv, "IV must not be null").clone();
        this.secretKeyBytes = Objects.requireNonNull(secretKeyBytes, "Secret key bytes must not be null").clone();
    }

    public byte[] getCiphertext() {
        return ciphertext.clone();
    }

    public byte[] getIv() {
        return iv.clone();
    }

    public byte[] getSecretKeyBytes() {
        return secretKeyBytes.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EncryptedDataResult that = (EncryptedDataResult) o;
        return Arrays.equals(ciphertext, that.ciphertext) &&
               Arrays.equals(iv, that.iv) &&
               Arrays.equals(secretKeyBytes, that.secretKeyBytes);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(ciphertext);
        result = 31 * result + Arrays.hashCode(iv);
        result = 31 * result + Arrays.hashCode(secretKeyBytes);
        return result;
    }
}
