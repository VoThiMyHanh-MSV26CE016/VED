package com.ved.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Hashes passwords so the real password is never saved in the database.
 */
public class PasswordUtil {

    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** A new random salt, as 32 hex characters. */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return toHex(salt);
    }

    /** SHA-256 of (salt + password), as 64 hex characters. */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return toHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // Every Java version must support SHA-256, so this should never happen
            throw new IllegalStateException("SHA-256 is not available.", e);
        }
    }

    /** True if the password matches the saved hash. */
    public static boolean verifyPassword(String password, String salt, String savedHash) {
        String hash = hashPassword(password, salt);
        // Compare in constant time, so the time taken does not give hints
        return MessageDigest.isEqual(
                hash.getBytes(StandardCharsets.UTF_8),
                savedHash.getBytes(StandardCharsets.UTF_8));
    }

    /** Turns bytes into hex text, for example {15, 255} -> "0fff". */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
