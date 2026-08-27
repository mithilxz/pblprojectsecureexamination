package com.exam.lifecycle.crypto.service;

/**
 * Mathematical utilities for Galois Field GF(256) arithmetic using primitive polynomial 0x11B.
 * GF(256) operates on single bytes (0..255) where addition/subtraction is bitwise XOR,
 * and multiplication/division uses logarithmic lookup tables.
 */
public final class GaloisField256 {

    private static final int PRIMITIVE_POLY = 0x11B; // x^8 + x^4 + x^3 + x + 1
    private static final int[] LOG = new int[256];
    private static final int[] EXP = new int[512];

    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            EXP[i] = x;
            LOG[x] = i;
            int next = (x << 1) ^ (((x & 0x80) != 0) ? PRIMITIVE_POLY : 0);
            x = next ^ x; // Multiply by 0x03 (primitive generator for 0x11B)
        }
        for (int i = 255; i < 512; i++) {
            EXP[i] = EXP[i - 255];
        }
    }

    private GaloisField256() {
        // Utility class
    }

    /**
     * Addition / Subtraction in GF(256) is bitwise XOR.
     */
    public static byte add(byte a, byte b) {
        return (byte) (a ^ b);
    }

    /**
     * Multiplication in GF(256).
     */
    public static byte mult(byte a, byte b) {
        int valA = a & 0xFF;
        int valB = b & 0xFF;
        if (valA == 0 || valB == 0) {
            return 0;
        }
        int logSum = LOG[valA] + LOG[valB];
        return (byte) EXP[logSum];
    }

    /**
     * Division in GF(256).
     */
    public static byte div(byte a, byte b) {
        int valA = a & 0xFF;
        int valB = b & 0xFF;
        if (valB == 0) {
            throw new ArithmeticException("Division by zero in GF(256)");
        }
        if (valA == 0) {
            return 0;
        }
        int logDiff = LOG[valA] - LOG[valB] + 255;
        return (byte) EXP[logDiff % 255];
    }

    /**
     * Evaluates polynomial f(x) = a0 + a1*x + a2*x^2 + ... + a_{k-1}*x^{k-1} in GF(256).
     *
     * @param coefficients Polynomial coefficients where coefficients[0] = a0 (secret byte)
     * @param x Evaluation point (x > 0)
     * @return Evaluated byte y = f(x)
     */
    public static byte evalPolynomial(byte[] coefficients, byte x) {
        byte result = 0;
        byte xPower = 1;
        for (byte coef : coefficients) {
            byte term = mult(coef, xPower);
            result = add(result, term);
            xPower = mult(xPower, x);
        }
        return result;
    }

    /**
     * Performs Lagrange interpolation at x = 0 to reconstruct the secret byte a0.
     * f(0) = sum_{i=1}^k ( y_i * prod_{j != i} ( x_j / (x_i XOR x_j) ) )
     *
     * @param xValues Array of evaluation points x_i
     * @param yValues Array of share evaluation values y_i
     * @return Reconstructed secret byte f(0)
     */
    public static byte interpolateAtZero(byte[] xValues, byte[] yValues) {
        int k = xValues.length;
        byte secret = 0;

        for (int i = 0; i < k; i++) {
            byte xi = xValues[i];
            byte yi = yValues[i];
            byte li = 1; // Lagrange basis polynomial L_i(0)

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    byte xj = xValues[j];
                    // num = xj, den = (xi XOR xj)
                    byte num = xj;
                    byte den = add(xi, xj);
                    byte term = div(num, den);
                    li = mult(li, term);
                }
            }

            byte weightedValue = mult(yi, li);
            secret = add(secret, weightedValue);
        }

        return secret;
    }
}
