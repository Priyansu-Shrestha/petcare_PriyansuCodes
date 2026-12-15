package com.example.petcare;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtils {

    private static final int ITERATIONS = 120000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 64;

    public static final String RULES =
            "Password must have: 8+ characters, an uppercase letter, "
                    + "a lowercase letter, a number and a special character (@ # $ ! etc.)";

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Set<String> COMMON = new HashSet<>(Arrays.asList(
            "password", "password1", "password123", "12345678", "123456789",
            "qwerty123", "iloveyou", "admin123", "welcome1", "letmein123"
    ));

    private PasswordUtils() { }

    // Returns null when the password is strong
    public static String validate(String p) {

        if (p == null || p.length() < MIN_LENGTH) {
            return "Password must be at least " + MIN_LENGTH + " characters";
        }

        if (p.length() > MAX_LENGTH) {
            return "Password must be at most " + MAX_LENGTH + " characters";
        }

        boolean upper = false, lower = false, digit = false, special = false;

        for (int i = 0; i < p.length(); i++) {

            char c = p.charAt(i);

            if (Character.isWhitespace(c)) {
                return "Password must not contain spaces";
            }

            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else special = true;
        }

        if (!upper) return "Add at least one uppercase letter (A-Z)";
        if (!lower) return "Add at least one lowercase letter (a-z)";
        if (!digit) return "Add at least one number (0-9)";
        if (!special) return "Add at least one special character (e.g. @ # $ !)";

        if (COMMON.contains(p.toLowerCase())) {
            return "That password is too common. Choose another one";
        }

        return null;
    }

    // format: pbkdf2$ALG$iterations$salt$hash
    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith("pbkdf2$");
    }

    public static String hash(String password) {

        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);

        String alg = "SHA256";
        byte[] hash;

        try {
            hash = derive(password, salt, ITERATIONS, "PBKDF2WithHmacSHA256");
        } catch (Exception e) {
            // API 24-25 do not have the SHA256 variant
            alg = "SHA1";
            try {
                hash = derive(password, salt, ITERATIONS, "PBKDF2WithHmacSHA1");
            } catch (Exception ex) {
                throw new IllegalStateException("Password hashing not available", ex);
            }
        }

        return "pbkdf2$" + alg + "$" + ITERATIONS + "$"
                + Base64.encodeToString(salt, Base64.NO_WRAP) + "$"
                + Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    public static boolean verify(String password, String stored) {

        if (!isHashed(stored) || password == null) {
            return false;
        }

        try {

            String[] parts = stored.split("\\$");

            if (parts.length != 5) {
                return false;
            }

            String algName = parts[1].equals("SHA1")
                    ? "PBKDF2WithHmacSHA1"
                    : "PBKDF2WithHmacSHA256";

            int iterations = Integer.parseInt(parts[2]);
            byte[] salt = Base64.decode(parts[3], Base64.NO_WRAP);
            byte[] expected = Base64.decode(parts[4], Base64.NO_WRAP);

            byte[] actual = derive(password, salt, iterations, algName);

            return MessageDigest.isEqual(expected, actual);

        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] derive(
            String password,
            byte[] salt,
            int iterations,
            String algorithm
    ) throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_BITS
        );

        return SecretKeyFactory.getInstance(algorithm)
                .generateSecret(spec)
                .getEncoded();
    }

    public static String generateOtp() {
        return String.format(java.util.Locale.US, "%06d", RANDOM.nextInt(1000000));
    }

    public static boolean constantTimeEquals(String a, String b) {

        if (a == null || b == null) {
            return false;
        }

        return MessageDigest.isEqual(a.getBytes(), b.getBytes());
    }
}