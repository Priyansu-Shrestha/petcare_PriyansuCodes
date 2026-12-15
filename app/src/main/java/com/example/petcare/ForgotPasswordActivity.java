package com.example.petcare;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Firebase password reset.
 *
 * The user receives a secure Firebase reset link by email.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailInput;
    private Button sendResetButton;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_forgot_password
        );

        auth =
                FirebaseAuth.getInstance();

        emailInput =
                findViewById(R.id.fpEmailInput);

        sendResetButton =
                findViewById(R.id.fpSendEmailButton);

        TextView backToLogin =
                findViewById(R.id.fpBackToLogin);

        sendResetButton.setOnClickListener(
                v -> sendResetEmail()
        );

        backToLogin.setOnClickListener(v -> {

            finish();

            AnimUtils.slideBack(this);
        });
    }

    private void sendResetEmail() {

        String email =
                emailInput.getText()
                        .toString()
                        .trim()
                        .toLowerCase();

        if (TextUtils.isEmpty(email)
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            emailInput.setError(
                    "Enter a valid email address"
            );

            emailInput.requestFocus();

            return;
        }

        sendResetButton.setEnabled(false);

        sendResetButton.setText(
                "Sending..."
        );

        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    sendResetButton.setEnabled(true);

                    sendResetButton.setText(
                            "Send Reset Link"
                    );

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                this,
                                "Password reset email sent. Check your inbox and spam folder.",
                                Toast.LENGTH_LONG
                        ).show();

                        emailInput.setText("");

                    } else {

                        Exception exception =
                                task.getException();

                        String message =
                                exception == null
                                        ? "Could not send reset email."
                                        : AuthUtils.friendlyError(exception);

                        Toast.makeText(
                                this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}