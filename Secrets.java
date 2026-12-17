package com.attendrix.app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Secrets {
    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    public static final class PasswordSecret {
        public final byte[] salt;
        public final byte[] hash;

        public PasswordSecret(byte[] salt, byte[] hash) {
            this.salt = salt;
            this.hash = hash;
        }
    }

    private Secrets() {
    }

    public static PasswordSecret hashPassword(char[] password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return new PasswordSecret(salt, pbkdf2(password, salt));
    }

    public static boolean verifyPassword(char[] password, byte[] salt, byte[] expectedHash) {
        if (password == null || salt == null || expectedHash == null || expectedHash.length == 0) {
            return false;
        }
        byte[] actual = pbkdf2(password, salt);
        boolean matches = MessageDigest.isEqual(actual, expectedHash);
        Arrays.fill(actual, (byte) 0);
        return matches;
    }

    public static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte piece : digest) {
                builder.append(String.format(java.util.Locale.US, "%02x", piece));
            }
            return builder.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public static void wipe(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException("Password hashing failed", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
