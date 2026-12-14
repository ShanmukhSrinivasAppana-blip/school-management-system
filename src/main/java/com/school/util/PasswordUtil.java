package com.school.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Utility class for secure password hashing and verification using SHA-256
 * and cryptographically random per-user salts.
 */
public final class PasswordUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String ALGORITHM = "SHA-256";

    private PasswordUtil() {
        // Private constructor for utility class
    }

    /**
     * Generates a 16-byte cryptographically secure random salt formatted as a 32-character hex string.
     *
     * @return 32-character hex salt
     */
    public static String generateSalt() {
        byte[] salt = new byte[16];
        SECURE_RANDOM.nextBytes(salt);
        return bytesToHex(salt);
    }

    /**
     * Hashes the given password with the provided salt using SHA-256.
     *
     * @param password the plaintext password
     * @param saltHex  the 32-character hex salt
     * @return 64-character hex SHA-256 hash
     */
    public static String hashPassword(String password, String saltHex) {
        if (password == null || saltHex == null) {
            throw new IllegalArgumentException("Password and salt must not be null");
        }
        return hashPassword(password.toCharArray(), saltHex);
    }

    /**
     * Hashes the given character array password with the provided salt using SHA-256.
     *
     * @param password the character array password
     * @param saltHex  the 32-character hex salt
     * @return 64-character hex SHA-256 hash
     */
    public static String hashPassword(char[] password, String saltHex) {
        if (password == null || saltHex == null) {
            throw new IllegalArgumentException("Password and salt must not be null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] saltBytes = hexToBytes(saltHex);
            digest.update(saltBytes);

            byte[] passwordBytes = new String(password).getBytes(StandardCharsets.UTF_8);
            byte[] hash = digest.digest(passwordBytes);

            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies a candidate password against the stored salt and hash using constant-time comparison.
     *
     * @param candidatePassword candidate password as char array
     * @param saltHex           stored salt in hex
     * @param expectedHash      stored hash in hex
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(char[] candidatePassword, String saltHex, String expectedHash) {
        if (candidatePassword == null || saltHex == null || expectedHash == null) {
            return false;
        }
        String calculatedHash = hashPassword(candidatePassword, saltHex);
        return MessageDigest.isEqual(
                calculatedHash.getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Verifies a candidate password against the stored salt and hash using constant-time comparison.
     *
     * @param candidatePassword candidate password as string
     * @param saltHex           stored salt in hex
     * @param expectedHash      stored hash in hex
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String candidatePassword, String saltHex, String expectedHash) {
        if (candidatePassword == null) {
            return false;
        }
        return verifyPassword(candidatePassword.toCharArray(), saltHex, expectedHash);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    /**
     * CLI helper to generate salt and hash for testing and seed data creation.
     */
    public static void main(String[] args) {
        String pwd = args.length > 0 ? args[0] : "Admin@123";
        String salt = generateSalt();
        String hash = hashPassword(pwd, salt);
        System.out.println("Password: " + pwd);
        System.out.println("Salt:     " + salt);
        System.out.println("Hash:     " + hash);
    }
}
