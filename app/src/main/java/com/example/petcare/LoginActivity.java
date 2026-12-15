package com.example.petcare;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

/**
 * Firebase Email/Password Login.
 *
 * Firebase handles:
 * - Authentication
 * - Email
 * - Password
 *
 * SQLite handles:
 * - Pets
 * - Tasks/Routines
 * - Expenses
 * - Local profile
 */
public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;

    private Button loginButton;
    private CharSequence loginButtonLabel;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private FirebaseAuth auth;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_MS = 30 * 1000L;

    private int failedAttempts = 0;
    private long lockedUntil = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // If the local session already exists, go directly to Home.
        if (sessionManager.isLoggedIn()) {

            startActivity(
                    new Intent(this, HomeActivity.class)
            );

            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        databaseHelper = new DatabaseHelper(this);
        auth = FirebaseAuth.getInstance();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        PasswordToggle.attach(passwordInput);

        loginButton = findViewById(R.id.loginButton);
        loginButtonLabel = loginButton.getText();

        Button registerText = findViewById(R.id.registerText);

        TextView forgotPasswordText =
                findViewById(R.id.forgotPasswordText);

        TextView backText =
                findViewById(R.id.loginBackText);

        AnimUtils.bounceClick(loginButton);
        AnimUtils.bounceClick(registerText);

        loginButton.setOnClickListener(
                v -> login()
        );

        registerText.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            this,
                            RegisterActivity.class
                    )
            );

            AnimUtils.slideForward(this);
        });

        forgotPasswordText.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            this,
                            ForgotPasswordActivity.class
                    )
            );

            AnimUtils.slideForward(this);
        });

        backText.setOnClickListener(v -> {

            finish();

            AnimUtils.slideBack(this);
        });
    }

    // =========================================================
    // FIREBASE EMAIL + PASSWORD LOGIN
    // =========================================================

    private void login() {

        String email =
                emailInput.getText()
                        .toString()
                        .trim()
                        .toLowerCase();

        String password =
                passwordInput.getText()
                        .toString();

        long now =
                System.currentTimeMillis();

        // -----------------------------
        // LOGIN LOCK
        // -----------------------------

        if (now < lockedUntil) {

            long seconds =
                    (lockedUntil - now) / 1000 + 1;

            Toast.makeText(
                    this,
                    "Too many attempts. Try again in "
                            + seconds
                            + " seconds.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // -----------------------------
        // VALIDATION
        // -----------------------------

        if (TextUtils.isEmpty(email)
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            emailInput.setError("Enter a valid email");
            emailInput.requestFocus();

            return;
        }

        if (TextUtils.isEmpty(password)) {

            passwordInput.setError("Enter your password");
            passwordInput.requestFocus();

            return;
        }

        setBusy(true);

        // -----------------------------
        // FIREBASE LOGIN
        // -----------------------------

        auth.signInWithEmailAndPassword(
                        email,
                        password
                )
                .addOnSuccessListener(result -> {

                    failedAttempts = 0;

                    FirebaseUser firebaseUser =
                            result.getUser();

                    onFirebaseLogin(firebaseUser);
                })
                .addOnFailureListener(e -> {

                    setBusy(false);

                    boolean wrongCredentials =
                            e instanceof FirebaseAuthInvalidCredentialsException
                                    || e instanceof FirebaseAuthInvalidUserException;

                    if (wrongCredentials) {

                        failedAttempts++;

                        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {

                            failedAttempts = 0;

                            lockedUntil =
                                    System.currentTimeMillis()
                                            + LOCK_MS;

                            Toast.makeText(
                                    this,
                                    "Too many failed attempts. Try again in 30 seconds.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }
                    }

                    Toast.makeText(
                            this,
                            AuthUtils.friendlyError(e),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // =========================================================
    // FIREBASE LOGIN → LOCAL SQLITE SESSION
    // =========================================================

    private void onFirebaseLogin(
            FirebaseUser firebaseUser
    ) {

        if (firebaseUser == null) {

            setBusy(false);

            Toast.makeText(
                    this,
                    "Login failed. Please try again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String email =
                firebaseUser.getEmail();

        if (TextUtils.isEmpty(email)) {

            setBusy(false);

            auth.signOut();

            Toast.makeText(
                    this,
                    "Firebase account does not have an email address.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        email =
                email.trim()
                        .toLowerCase();

        String name =
                firebaseUser.getDisplayName();

        if (TextUtils.isEmpty(name)) {

            if (email.contains("@")) {

                name =
                        email.substring(
                                0,
                                email.indexOf("@")
                        );

            } else {

                name = email;
            }
        }

        String phone =
                firebaseUser.getPhoneNumber();

        if (phone == null) {
            phone = "";
        }

        /*
         * IMPORTANT:
         *
         * This creates or finds the local SQLite profile.
         *
         * Pets/tasks/expenses stay on this device.
         */
        User localUser =
                databaseHelper.getOrCreateFirebaseUser(
                        name,
                        email,
                        phone
                );

        if (localUser == null) {

            setBusy(false);

            auth.signOut();

            Toast.makeText(
                    this,
                    "Could not open your local PetCare profile.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Create local application session.
        sessionManager.createSession(
                localUser.getId(),
                localUser.getName(),
                localUser.getEmail()
        );

        Toast.makeText(
                this,
                "Welcome back!",
                Toast.LENGTH_SHORT
        ).show();

        startActivity(
                new Intent(
                        this,
                        HomeActivity.class
                )
        );

        AnimUtils.slideForward(this);

        finish();
    }

    // =========================================================
    // BUTTON STATE
    // =========================================================

    private void setBusy(boolean busy) {

        loginButton.setEnabled(!busy);

        loginButton.setText(
                busy
                        ? "Signing in..."
                        : loginButtonLabel
        );
    }
}