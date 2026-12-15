package com.example.petcare;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    // Header
    private ImageView homeAvatar;
    private TextView greetingText;
    private TextView dateText;

    // Stats
    private TextView petCountText;
    private TextView taskCountText;
    private TextView completedCountText;

    // Alerts / progress / spending / tip
    private View overdueBanner;
    private TextView overdueText;
    private LinearProgressIndicator progressTasks;
    private TextView progressText;
    private TextView monthSpentText;
    private TextView tipText;

    // Lists
    private LinearLayout petsStripContainer;
    private LinearLayout todaysRoutinesContainer;

    private static final String[] TIPS = {
            "Fresh water should be available to your pet at all times.",
            "Regular brushing keeps the coat healthy and reduces shedding.",
            "Dogs need daily walks; cats love a few minutes of play every day.",
            "Keep vaccinations and vet check-ups on schedule.",
            "Feed at the same times each day to build a healthy routine.",
            "Trim nails regularly and check ears and teeth once a week.",
            "Never give chocolate, grapes or onions to dogs and cats."
    };

    private final ActivityResultLauncher<String> photoPicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            saveProfilePhoto(uri);
                        }
                    }
            );

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_home);

        databaseHelper = new DatabaseHelper(this);

        bindViews();
        setupClicks();

        dateText.setText(
                new SimpleDateFormat("EEEE, d MMM", Locale.getDefault())
                        .format(Calendar.getInstance().getTime())
        );

        int day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        tipText.setText(TIPS[day % TIPS.length]);
    }

    private void bindViews() {

        homeAvatar = findViewById(R.id.homeAvatarBadge);
        greetingText = findViewById(R.id.greetingText);
        dateText = findViewById(R.id.dateText);

        petCountText = findViewById(R.id.petCountText);
        taskCountText = findViewById(R.id.taskCountText);
        completedCountText = findViewById(R.id.completedCountText);

        overdueBanner = findViewById(R.id.overdueBanner);
        overdueText = findViewById(R.id.overdueText);
        progressTasks = findViewById(R.id.progressTasks);
        progressText = findViewById(R.id.progressText);
        monthSpentText = findViewById(R.id.monthSpentText);
        tipText = findViewById(R.id.tipText);

        petsStripContainer = findViewById(R.id.petsStripContainer);
        todaysRoutinesContainer = findViewById(R.id.todaysRoutinesContainer);
    }

    private void setupClicks() {

        View quickAddRoutineButton = findViewById(R.id.quickAddRoutineButton);
        AnimUtils.bounceClick(quickAddRoutineButton);

        quickAddRoutineButton.setOnClickListener(v ->
                startActivity(new Intent(this, CreateRoutineActivity.class)));

        findViewById(R.id.addPetQuickLink).setOnClickListener(v -> openPets());
        findViewById(R.id.seeAllRoutinesLink).setOnClickListener(v -> openRoutines());

        // Header avatar: tap = open profile, pencil = change photo
        homeAvatar.setOnClickListener(v -> openProfile());
        findViewById(R.id.btnHomeEditPhoto).setOnClickListener(v -> photoPicker.launch("image/*"));

        // Quick action tiles
        findViewById(R.id.tileAddPet).setOnClickListener(v -> openPets());
        findViewById(R.id.tileAddRoutine).setOnClickListener(v ->
                startActivity(new Intent(this, CreateRoutineActivity.class)));
        findViewById(R.id.tileExpenses).setOnClickListener(v -> openExpenses());
        findViewById(R.id.tileProfile).setOnClickListener(v -> openProfile());

        // Cards
        overdueBanner.setOnClickListener(v -> openRoutines());
        findViewById(R.id.cardMonthSpend).setOnClickListener(v -> openExpenses());

        // Bottom navigation
        findViewById(R.id.navHome).setOnClickListener(v -> { /* already on Home */ });
        findViewById(R.id.navAddPet).setOnClickListener(v -> openPets());
        findViewById(R.id.navRoutines).setOnClickListener(v -> openRoutines());
        findViewById(R.id.navExpenses).setOnClickListener(v -> openExpenses());
        findViewById(R.id.navProfile).setOnClickListener(v -> openProfile());
    }

    // =========================================================
    // ON RESUME: refresh everything
    // =========================================================

    @Override
    protected void onResume() {
        super.onResume();

        if (!sessionManager.isLoggedIn()) {
            return;
        }

        int userId = sessionManager.getUserId();

        greetingText.setText(greeting() + ", " + sessionManager.getName() + "!");

        loadProfilePhoto(userId);
        loadStats(userId);
        loadMonthSpending(userId);
        loadPetsStrip(userId);
        loadTodaysRoutines(userId);
    }

    private String greeting() {

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    // =========================================================
    // STATS, PROGRESS, SPENDING
    // =========================================================

    private void loadStats(int userId) {

        int pets = databaseHelper.getPetCount(userId);
        int total = databaseHelper.getTaskCount(userId);
        int done = databaseHelper.getCompletedTaskCount(userId);

        petCountText.setText(String.valueOf(pets));
        taskCountText.setText(String.valueOf(total));
        completedCountText.setText(String.valueOf(done));

        if (total <= 0) {
            progressTasks.setProgress(0);
            progressText.setText("No routines yet. Add your first one!");
        } else {
            int percent = Math.min(100, done * 100 / total);
            progressTasks.setProgress(percent);
            progressText.setText(done + " of " + total + " routines completed (" + percent + "%)");
        }
    }

    private void loadMonthSpending(int userId) {

        String monthPrefix = new SimpleDateFormat("MMM yyyy", Locale.US)
                .format(Calendar.getInstance().getTime());

        double month = databaseHelper.getMonthExpenses(userId, monthPrefix);

        monthSpentText.setText(String.format(Locale.US, "Rs. %.2f", month));
    }

    // =========================================================
    // PROFILE PHOTO
    // =========================================================

    private void loadProfilePhoto(int userId) {

        User user = databaseHelper.getUserById(userId);

        if (user == null) {
            return;
        }

        String path = user.getPhotoPath();

        if (path == null || path.trim().isEmpty()) {
            homeAvatar.setImageResource(android.R.drawable.ic_menu_myplaces);
            return;
        }

        File file = new File(path);

        if (!file.exists()) {
            return;
        }

        Bitmap bitmap = decodeScaled(file.getAbsolutePath(), 256);

        if (bitmap != null) {
            homeAvatar.setImageBitmap(bitmap);
        }
    }

    private void saveProfilePhoto(Uri uri) {

        int userId = sessionManager.getUserId();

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

            databaseHelper.updateUserPhoto(userId, out.getAbsolutePath());

            Bitmap bitmap = decodeScaled(out.getAbsolutePath(), 256);

            if (bitmap != null) {
                homeAvatar.setImageBitmap(bitmap);
            }

            Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            e.printStackTrace();
            Toast.makeText(this, "Failed to update profile picture", Toast.LENGTH_SHORT).show();
        }
    }

    /** Downsamples the image and fixes camera rotation using EXIF data. */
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
    // PETS STRIP
    // =========================================================

    private void loadPetsStrip(int userId) {

        petsStripContainer.removeAllViews();

        List<Pet> pets = databaseHelper.getPets(userId);

        if (pets.isEmpty()) {

            TextView empty = new TextView(this);
            empty.setText("No pets added yet");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(13);
            petsStripContainer.addView(empty);

            return;
        }

        for (Pet pet : pets) {

            TextView chip = new TextView(this);

            chip.setText(petEmoji(pet.getType()) + "  " + pet.getName());
            chip.setTextColor(getColor(R.color.primary));
            chip.setTextSize(14);
            chip.setBackgroundResource(R.drawable.chip_pet);
            chip.setPadding(28, 18, 28, 18);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(12);
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> openPets());

            petsStripContainer.addView(chip);
        }
    }

    // =========================================================
    // TODAY'S ROUTINES + OVERDUE BANNER
    // =========================================================

    private void loadTodaysRoutines(int userId) {

        todaysRoutinesContainer.removeAllViews();

        List<Task> tasks = databaseHelper.getTasks(userId);

        List<Task> pending = new ArrayList<>();
        int overdue = 0;

        for (Task t : tasks) {

            if (!t.isCompleted()) {

                pending.add(t);

                if (TaskTimeUtils.isOverdue(t)) {
                    overdue++;
                }
            }
        }

        // Overdue banner
        if (overdue > 0) {
            overdueBanner.setVisibility(View.VISIBLE);
            overdueText.setText("⚠️  " + overdue + (overdue == 1
                    ? " routine is overdue. Tap to review."
                    : " routines are overdue. Tap to review."));
        } else {
            overdueBanner.setVisibility(View.GONE);
        }

        if (pending.isEmpty()) {

            TextView empty = new TextView(this);
            empty.setText("No pending routines. You're all caught up!");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(13);
            empty.setPadding(4, 8, 4, 8);
            todaysRoutinesContainer.addView(empty);

            return;
        }

        int limit = Math.min(3, pending.size());

        for (int i = 0; i < limit; i++) {

            Task task = pending.get(i);

            View row = LayoutInflater.from(this)
                    .inflate(R.layout.item_task_row, todaysRoutinesContainer, false);

            CheckBox check = row.findViewById(R.id.rowCheck);
            TextView title = row.findViewById(R.id.rowTitle);
            TextView subtitle = row.findViewById(R.id.rowSubtitle);
            TextView time = row.findViewById(R.id.rowTime);
            View missedBadge = row.findViewById(R.id.rowMissedBadge);

            check.setChecked(false);
            title.setText(task.getTitle());
            subtitle.setText(task.getDate());
            time.setText(task.getTime());

            missedBadge.setVisibility(
                    TaskTimeUtils.isOverdue(task) ? View.VISIBLE : View.GONE
            );

            row.setOnClickListener(v -> openRoutines());

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.bottomMargin = 10;
            row.setLayoutParams(params);

            todaysRoutinesContainer.addView(row);
        }
    }

    private String petEmoji(String type) {

        if (type == null) {
            return "\uD83D\uDC3E";
        }

        switch (type) {
            case "Dog": return "\uD83D\uDC36";
            case "Cat": return "\uD83D\uDC31";
            case "Bird": return "\uD83D\uDC26";
            case "Rabbit": return "\uD83D\uDC30";
            default: return "\uD83D\uDC3E";
        }
    }

    // =========================================================
    // NAVIGATION
    // =========================================================

    private void openPets() {
        startActivity(new Intent(this, MyPetsActivity.class));
    }

    private void openRoutines() {
        startActivity(new Intent(this, TasksRoutinesActivity.class));
    }

    private void openExpenses() {
        startActivity(new Intent(this, ExpensesActivity.class));
    }

    private void openProfile() {
        startActivity(new Intent(this, ProfileActivity.class));
    }
}