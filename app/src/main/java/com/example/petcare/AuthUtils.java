package com.example.petcare;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public final class AuthUtils {

    // Used when the user types a local number without a country code
    public static final String DEFAULT_COUNTRY_CODE = "+977";

    private AuthUtils() { }

    // Returns +<countrycode><number> or null when invalid
    public static String normalizePhone(String raw) {

        if (raw == null) {
            return null;
        }

        String p = raw.trim()
                .replace(" ", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "");

        if (p.startsWith("00")) {
            p = "+" + p.substring(2);
        }

        if (!p.startsWith("+")) {

            if (p.startsWith("0")) {
                p = p.substring(1);
            }

            p = DEFAULT_COUNTRY_CODE + p;
        }

        return p.matches("\\+[1-9][0-9]{7,14}") ? p : null;
    }

    public static boolean isInvalidCode(Exception e) {

        return e instanceof FirebaseAuthInvalidCredentialsException
                && "ERROR_INVALID_VERIFICATION_CODE".equals(
                ((FirebaseAuthInvalidCredentialsException) e).getErrorCode());
    }

    public static String friendlyError(Exception e) {

        if (e instanceof FirebaseNetworkException) {
            return "No internet connection";
        }

        if (e instanceof FirebaseTooManyRequestsException) {
            return "Too many attempts. Please try again later";
        }

        if (e instanceof FirebaseAuthUserCollisionException) {
            return "This email or phone number is already registered";
        }

        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak";
        }

        if (isInvalidCode(e)) {
            return "Incorrect OTP";
        }

        if (e instanceof FirebaseAuthInvalidCredentialsException) {

            String code = ((FirebaseAuthInvalidCredentialsException) e).getErrorCode();

            if ("ERROR_INVALID_PHONE_NUMBER".equals(code)) {
                return "Invalid phone number";
            }

            return "Invalid email or password";
        }

        if (e instanceof FirebaseAuthInvalidUserException) {
            return "Invalid email or password";
        }

        if (e instanceof FirebaseAuthException) {

            String code = ((FirebaseAuthException) e).getErrorCode();

            if ("ERROR_SESSION_EXPIRED".equals(code)) {
                return "OTP expired. Request a new one";
            }

            if ("ERROR_QUOTA_EXCEEDED".equals(code)) {
                return "SMS limit reached. Try again later";
            }

            if ("ERROR_REQUIRES_RECENT_LOGIN".equals(code)) {
                return "Session expired. Please verify again";
            }
        }

        String message = e.getMessage();

        if (message != null) {

            String lower = message.toLowerCase();

            if (lower.contains("not authorized")
                    || lower.contains("play integrity")
                    || lower.contains("safetynet")
                    || lower.contains("app identifier")) {

                return "Phone verification blocked. Add SHA-1 / SHA-256 in Firebase "
                        + "console and use a device with Google Play";
            }

            return message;
        }

        return "Something went wrong. Please try again";
    }
}