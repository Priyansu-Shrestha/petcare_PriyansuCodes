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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

/**
 * Firebase Email/Password registration.
 *
 * Firebase:
 * - Email
 * - Password
 * - Firebase UID
 *
 * Local SQLite:
 * - Name
 * - Phone
 * - Pets
 * - Tasks/Routines
 * - Expenses
 * - Other local profile information
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText emailInput;
    private EditText phoneInput;
    private EditText passwordInput;
    private EditText confirmPasswordInput;

    private Button registerButton;
    private CharSequence registerButtonLabel;

    private FirebaseAuth auth;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        databaseHelper = new DatabaseHelper(this);

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);

        registerButton = findViewById(R.id.registerButton);
        registerButtonLabel = registerButton.getText();

        TextView loginText = findViewById(R.id.loginText);

        PasswordToggle.attach(passwordInput);
        PasswordToggle.attach(confirmPasswordInput);

        phoneInput.setHint("Phone number (optional)");

        AnimUtils.bounceClick(registerButton);

        registerButton.setOnClickListener(v -> register());

        loginText.setOnClickListener(v -> {
            finish();
            AnimUtils.slideBack(this);
        });
    }

    private void register() {

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim().toLowerCase();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmPassword = confirmPasswordInput.getText().toString();

        // -----------------------------
        // VALIDATION
        // -----------------------------

        if (TextUtils.isEmpty(name)) {
            nameInput.setError("Enter your name");
            nameInput.requestFocus();
            return;
        }

        if (name.length() < 2) {
            nameInput.setError("Enter a valid name");
            nameInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)
                || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            emailInput.setError("Enter a valid email");
            emailInput.requestFocus();
            return;
        }

        String passwordProblem = PasswordUtils.validate(password);

        if (passwordProblem != null) {
            passwordInput.setError(passwordProblem);
            passwordInput.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        // Phone is OPTIONAL.
        // If entered, validate the format.
        String normalizedPhone;

        if (!TextUtils.isEmpty(phone)) {

            normalizedPhone = AuthUtils.normalizePhone(phone);

            if (normalizedPhone == null) {
                phoneInput.setError(
                        "Enter a valid phone number, e.g. +97798XXXXXXXX"
                );
                phoneInput.requestFocus();
                return;
            }
        } else {
            normalizedPhone = "";
        }

        setBusy(true);

        // -----------------------------
        // CHECK FIREBASE ACCOUNT
        // -----------------------------

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {

                    FirebaseUser firebaseUser = result.getUser();

                    if (firebaseUser == null) {

                        setBusy(false);

                        Toast.makeText(
                                this,
                                "Account creation failed",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    updateFirebaseProfile(
                            firebaseUser,
                            name,
                            normalizedPhone
                    );
                })
                .addOnFailureListener(e -> {

                    setBusy(false);

                    Toast.makeText(
                            this,
                            AuthUtils.friendlyError(e),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void updateFirebaseProfile(
            FirebaseUser firebaseUser,
            String name,
            String phone
    ) {

        UserProfileChangeRequest profile =
                new UserProfileChangeRequest.Builder()
                        .setDisplayName(name)
                        .build();

        firebaseUser.updateProfile(profile)
                .addOnCompleteListener(profileTask -> {

                    // Create the LOCAL SQLite user.
                    //
                    // Pets/tasks/expenses will later use this local user ID.
                    User localUser =
                            databaseHelper.getOrCreateFirebaseUser(
                                    name,
                                    firebaseUser.getEmail(),
                                    phone
                            );

                    if (localUser == null) {

                        // Firebase account exists, but local database failed.
                        auth.signOut();

                        setBusy(false);

                        Toast.makeText(
                                this,
                                "Firebase account created, but local profile could not be created.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    // Send verification email.
                    firebaseUser.sendEmailVerification()
                            .addOnCompleteListener(emailTask -> {

                                auth.signOut();

                                setBusy(false);

                                Toast.makeText(
                                        this,
                                        "Account created successfully. Check your email for verification, then log in.",
                                        Toast.LENGTH_LONG
                                ).show();

                                finish();
                                AnimUtils.slideBack(this);
                            });
                });
    }

    private void setBusy(boolean busy) {

        registerButton.setEnabled(!busy);

        registerButton.setText(
                busy
                        ? "Creating account..."
                        : registerButtonLabel
        );
    }
}