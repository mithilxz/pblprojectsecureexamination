package com.exam.lifecycle.crypto.dto;

import java.util.Arrays;
import java.util.Objects;

/**
 * Represents a single Shamir Secret Share evaluated at x = shareIndex.
 */
public class SecretShareDto {

    private final int shareIndex; // x evaluation point (1-indexed, 1 <= x <= n)
    private final byte[] shareValue; // y evaluation bytes f(x)
    private final int threshold; // k required shares
    private final int totalShares; // n total shares

    public SecretShareDto(int shareIndex, byte[] shareValue, int threshold, int totalShares) {
        if (shareIndex <= 0) {
            throw new IllegalArgumentException("Share index must be positive (x > 0)");
        }
        if (threshold <= 0 || threshold > totalShares) {
            throw new IllegalArgumentException("Invalid threshold k or total shares n");
        }
        this.shareIndex = shareIndex;
        this.shareValue = Objects.requireNonNull(shareValue, "Share value must not be null").clone();
        this.threshold = threshold;
        this.totalShares = totalShares;
    }

    public int getShareIndex() {
        return shareIndex;
    }

    public byte[] getShareValue() {
        return shareValue.clone();
    }

    public int getThreshold() {
        return threshold;
    }

    public int getTotalShares() {
        return totalShares;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SecretShareDto shareDto = (SecretShareDto) o;
        return shareIndex == shareDto.shareIndex &&
               threshold == shareDto.threshold &&
               totalShares == shareDto.totalShares &&
               Arrays.equals(shareValue, shareDto.shareValue);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(shareIndex, threshold, totalShares);
        result = 31 * result + Arrays.hashCode(shareValue);
        return result;
    }
}
