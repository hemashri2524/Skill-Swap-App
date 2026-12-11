package com.skillswap.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Provides salted PBKDF2 password hashing and constant-time verification.
 */
public final class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(String rawPassword, String base64Salt) {
        if (rawPassword == null || base64Salt == null) {
            throw new IllegalArgumentException("Password and salt cannot be null");
        }
        try {
            byte[] salt = Base64.getDecoder().decode(base64Salt);
            PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to hash password", e);
        }
    }

    public static boolean verifyPassword(String rawPassword, String expectedBase64Hash, String base64Salt) {
        if (rawPassword == null || expectedBase64Hash == null || base64Salt == null) {
            return false;
        }
        try {
            String computed = hashPassword(rawPassword, base64Salt);
            byte[] expectedBytes = Base64.getDecoder().decode(expectedBase64Hash);
            byte[] actualBytes = Base64.getDecoder().decode(computed);
            return MessageDigest.isEqual(expectedBytes, actualBytes);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
