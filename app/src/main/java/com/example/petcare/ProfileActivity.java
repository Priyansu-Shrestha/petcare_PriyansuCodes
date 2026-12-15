package com.example.petcare;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    // Header
    private ImageView imgProfile;
    private ImageView btnEditPhoto;
    private ImageView btnBack;
    private TextView tvProfileName;
    private TextView tvProfileEmail;

    // Stats
    private TextView tvStatPets;
    private TextView tvStatRoutines;
    private TextView tvStatDone;
    private TextView tvStatSpent;

    // Personal info
    private EditText etName;
    private EditText etEmail;
    private EditText etPhone;

    // Password
    private View llPasswordSection;
    private TextView tvPasswordArrow;
    private EditText etCurrentPassword;
    private EditText etNewPassword;
    private EditText etConfirmPassword;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private int userId;
    private String userEmail = "";
    private String selectedPhotoPath = "";

    // =========================================================
    // IMAGE PICKER
    // =========================================================

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            saveProfileImage(uri);
                        }
                    }
            );

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        userId = sessionManager.getUserId();

        if (userId <= 0) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }

        bindViews();
        setupClicks();
        loadUserData();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (userId > 0) {
            loadStats();
        }
    }

    // =========================================================
    // VIEWS + CLICKS
    // =========================================================

    private void bindViews() {

        imgProfile = findViewById(R.id.imgProfile);
        btnEditPhoto = findViewById(R.id.btnEditPhoto);
        btnBack = findViewById(R.id.btnBack);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);

        tvStatPets = findViewById(R.id.tvStatPets);
        tvStatRoutines = findViewById(R.id.tvStatRoutines);
        tvStatDone = findViewById(R.id.tvStatDone);
        tvStatSpent = findViewById(R.id.tvStatSpent);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);

        llPasswordSection = findViewById(R.id.llPasswordSection);
        tvPasswordArrow = findViewById(R.id.tvPasswordArrow);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        PasswordToggle.attach(etCurrentPassword);
        PasswordToggle.attach(etNewPassword);
        PasswordToggle.attach(etConfirmPassword);
    }

    private void setupClicks() {

        btnBack.setOnClickListener(v -> finish());

        btnEditPhoto.setOnClickListener(v -> showPhotoOptions());
        imgProfile.setOnClickListener(v -> showPhotoOptions());

        findViewById(R.id.btnSave).setOnClickListener(v -> saveProfile());

        findViewById(R.id.rowChangePassword).setOnClickListener(v -> togglePasswordSection());
        findViewById(R.id.btnChangePassword).setOnClickListener(v -> changePassword());

        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        findViewById(R.id.rowMyPets).setOnClickListener(v ->
                startActivity(new Intent(this, MyPetsActivity.class)));

        findViewById(R.id.rowRoutines).setOnClickListener(v ->
                startActivity(new Intent(this, TasksRoutinesActivity.class)));

        findViewById(R.id.rowExpenses).setOnClickListener(v ->
                startActivity(new Intent(this, ExpensesActivity.class)));

        // Bottom navigation
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent i = new Intent(this, HomeActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });

        findViewById(R.id.navAddPet).setOnClickListener(v ->
                startActivity(new Intent(this, MyPetsActivity.class)));

        findViewById(R.id.navRoutines).setOnClickListener(v ->
                startActivity(new Intent(this, TasksRoutinesActivity.class)));

        findViewById(R.id.navExpenses).setOnClickListener(v ->
                startActivity(new Intent(this, ExpensesActivity.class)));

        findViewById(R.id.navProfile).setOnClickListener(v -> { /* already here */ });
    }

    // =========================================================
    // LOAD USER + STATS
    // =========================================================

    private void loadUserData() {

        User user = databaseHelper.getUserById(userId);

        if (user == null) {
            Toast.makeText(this, "User information not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = user.getName() == null ? "" : user.getName();
        userEmail = user.getEmail() == null ? "" : user.getEmail();

        etName.setText(name);
        etEmail.setText(userEmail);

        if (user.getPhone() != null) {
            etPhone.setText(user.getPhone());
        }

        tvProfileName.setText(name.isEmpty() ? "Your Name" : name);
        tvProfileEmail.setText(userEmail);

        String photoPath = user.getPhotoPath();

        if (photoPath != null && !photoPath.trim().isEmpty()) {
            selectedPhotoPath = photoPath;
            loadProfileImage(photoPath);
        }
    }

    private void loadStats() {

        tvStatPets.setText(String.valueOf(databaseHelper.getPetCount(userId)));
        tvStatRoutines.setText(String.valueOf(databaseHelper.getTaskCount(userId)));
        tvStatDone.setText(String.valueOf(databaseHelper.getCompletedTaskCount(userId)));

        double spent = databaseHelper.getTotalExpenses(userId);
        tvStatSpent.setText(String.format(Locale.US, "Rs. %.0f", spent));
    }

    // =========================================================
    // PHOTO: OPTIONS, LOAD, SAVE, REMOVE
    // =========================================================

    private void showPhotoOptions() {

        boolean hasPhoto = selectedPhotoPath != null && !selectedPhotoPath.trim().isEmpty();

        String[] options = hasPhoto
                ? new String[]{"Choose from gallery", "Remove photo"}
                : new String[]{"Choose from gallery"};

        new MaterialAlertDialogBuilder(this)
                .setTitle("Profile picture")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        galleryLauncher.launch("image/*");
                    } else {
                        removeProfileImage();
                    }
                })
                .show();
    }

    private void loadProfileImage(String path) {

        File file = new File(path);

        if (!file.exists()) {
            return;
        }

        Bitmap bitmap = decodeScaled(file.getAbsolutePath(), 512);

        if (bitmap != null) {
            imgProfile.setImageBitmap(bitmap);
        }
    }

    private void saveProfileImage(Uri uri) {

        try (InputStream in = getContentResolver().openInputStream(uri)) {

            if (in == null) {
                Toast.makeText(this, "Unable to open selected image", Toast.LENGTH_SHORT).show();
                return;
            }

            File dir = new File(getFilesDir(), "profile_images");

            if (!dir.exists() && !dir.mkdirs()) {
                Toast.makeText(this, "Unable to create image folder", Toast.LENGTH_SHORT).show();
                return;
            }

            File out = new File(dir, "profile_" + userId + ".jpg");

            try (FileOutputStream fos = new FileOutputStream(out)) {

                byte[] buffer = new byte[8192];
                int read;

                while ((read = in.read(buffer)) != -1) {
                    fos.write(buffer, 0, read);
                }

                fos.flush();
            }

            selectedPhotoPath = out.getAbsolutePath();

            Bitmap bitmap = decodeScaled(selectedPhotoPath, 512);

            if (bitmap != null) {
                imgProfile.setImageBitmap(bitmap);
            }

            boolean saved = databaseHelper.updateUserPhoto(userId, selectedPhotoPath);

            Toast.makeText(
                    this,
                    saved ? "Profile picture updated" : "Image saved but database was not updated",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {

            e.printStackTrace();
            Toast.makeText(this, "Failed to update profile picture", Toast.LENGTH_SHORT).show();
        }
    }

    private void removeProfileImage() {

        if (selectedPhotoPath != null && !selectedPhotoPath.trim().isEmpty()) {

            File file = new File(selectedPhotoPath);

            if (file.exists()) {
                file.delete();
            }
        }

        selectedPhotoPath = "";

        databaseHelper.updateUserPhoto(userId, "");

        imgProfile.setImageResource(android.R.drawable.ic_menu_myplaces);

        Toast.makeText(this, "Profile picture removed", Toast.LENGTH_SHORT).show();
    }

    /** Decodes a downsampled bitmap and fixes camera rotation using EXIF data. */
    private Bitmap decodeScaled(String path, int targetSize) {

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);

        int sample = 1;

        while (bounds.outWidth / (sample * 2) >= targetSize
                && bounds.outHeight / (sample * 2) >= targetSize) {
            sample *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;

        Bitmap bitmap = BitmapFactory.decodeFile(path, opts);

        if (bitmap == null) {
            return null;
        }

        try {

            ExifInterface exif = new ExifInterface(path);

            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );

            int degrees = 0;

            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                degrees = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                degrees = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                degrees = 270;
            }

            if (degrees != 0) {

                Matrix matrix = new Matrix();
                matrix.postRotate(degrees);

                return Bitmap.createBitmap(
                        bitmap, 0, 0,
                        bitmap.getWidth(), bitmap.getHeight(),
                        matrix, true
                );
            }

        } catch (Exception ignored) {
        }

        return bitmap;
    }

    // =========================================================
    // SAVE PROFILE
    // =========================================================

    private void saveProfile() {

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter your name");
            etName.requestFocus();
            return;
        }

        int updated = databaseHelper.updateUserProfile(userId, name, phone);

        if (updated > 0) {

            // Keep session in sync so the Home greeting shows the new name
            sessionManager.createSession(userId, name, userEmail);

            tvProfileName.setText(name);

            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this, "No profile changes were saved", Toast.LENGTH_SHORT).show();
        }
    }

    // =========================================================
    // CHANGE PASSWORD
    // =========================================================

    private void togglePasswordSection() {

        boolean open = llPasswordSection.getVisibility() == View.VISIBLE;

        llPasswordSection.setVisibility(open ? View.GONE : View.VISIBLE);
        tvPasswordArrow.setText(open ? "›" : "⌄");
    }

    private void changePassword() {

        String current = etCurrentPassword.getText().toString();
        String newPass = etNewPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (current.isEmpty()) {
            etCurrentPassword.setError("Enter your current password");
            etCurrentPassword.requestFocus();
            return;
        }

        String problem = PasswordUtils.validate(newPass);

        if (problem != null) {
            etNewPassword.setError(problem);
            etNewPassword.requestFocus();
            return;
        }

        if (newPass.equals(current)) {
            etNewPassword.setError("New password must be different");
            etNewPassword.requestFocus();
            return;
        }

        if (!newPass.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser == null) {
            Toast.makeText(
                    this,
                    "Please log out and log in again to change your password",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        AuthCredential credential =
                EmailAuthProvider.getCredential(userEmail, current);

        firebaseUser.reauthenticate(credential)
                .addOnSuccessListener(r ->
                        firebaseUser.updatePassword(newPass)
                                .addOnSuccessListener(v -> {

                                    etCurrentPassword.setText("");
                                    etNewPassword.setText("");
                                    etConfirmPassword.setText("");

                                    togglePasswordSection();

                                    Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, AuthUtils.friendlyError(e), Toast.LENGTH_LONG).show()
                                )
                )
                .addOnFailureListener(e -> {
                    etCurrentPassword.setError("Current password is incorrect");
                    etCurrentPassword.requestFocus();
                });
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    private void confirmLogout() {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Logout", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    sessionManager.logout();
                    goToLogin();
                    sessionManager.logout();
                    goToLogin();
                })
                .show();
    }

    private void goToLogin() {

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}