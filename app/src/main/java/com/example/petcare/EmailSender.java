package com.example.petcare;

import android.os.Handler;
import android.os.Looper;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Sends the password-reset OTP through Gmail SMTP.
 *
 * SETUP (one time):
 * 1. Use a Gmail account for the app.
 * 2. Turn on 2-Step Verification for that account.
 * 3. Google Account > Security > App passwords > create one (16 characters).
 * 4. Put the Gmail address and the app password below (no spaces).
 */
public final class EmailSender {

    private static final String SENDER_EMAIL = "yourgmail@gmail.com";
    private static final String SENDER_APP_PASSWORD = "xxxxxxxxxxxxxxxx";

    public interface Callback {
        void onResult(boolean success, String error);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private EmailSender() { }

    public static void sendOtp(final String toEmail, final String otp, final Callback callback) {

        if (SENDER_EMAIL.startsWith("yourgmail") || SENDER_APP_PASSWORD.startsWith("xxxx")) {
            MAIN.post(() -> callback.onResult(
                    false,
                    "Email sender is not configured (open EmailSender.java)"
            ));
            return;
        }

        EXECUTOR.execute(() -> {

            boolean ok = false;
            String error = null;

            try {

                Thread.currentThread().setContextClassLoader(
                        Session.class.getClassLoader()
                );

                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.starttls.required", "true");
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");
                props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
                props.put("mail.smtp.ssl.protocols", "TLSv1.2");
                props.put("mail.smtp.connectiontimeout", "15000");
                props.put("mail.smtp.timeout", "15000");
                props.put("mail.smtp.writetimeout", "15000");

                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(SENDER_EMAIL, SENDER_APP_PASSWORD);
                    }
                });

                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(SENDER_EMAIL, "PetCare"));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject("PetCare password reset code");
                message.setText(
                        "Hello,\n\n"
                                + "Your PetCare verification code is: " + otp + "\n\n"
                                + "This code expires in 10 minutes. "
                                + "Do not share it with anyone.\n\n"
                                + "If you did not request a password reset, you can ignore this email.\n\n"
                                + "- PetCare"
                );

                Transport.send(message);

                ok = true;

            } catch (Exception e) {

                error = (e.getMessage() == null)
                        ? "Check your internet connection"
                        : "Check internet / Gmail app password";
            }

            final boolean fOk = ok;
            final String fError = error;

            MAIN.post(() -> callback.onResult(fOk, fError));
        });
    }
}