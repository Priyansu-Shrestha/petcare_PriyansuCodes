package com.example.petcare;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class TasksRoutinesActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SessionManager session;

    private ListView list;
    private TaskListAdapter adapter;
    private final List<Task> tasks = new ArrayList<>();

    private LinearLayout emptyContainer;

    private TextView pendingCountText;
    private TextView completedCountText;

    private TextView chipAll;
    private TextView chipPending;
    private TextView chipCompleted;

    private String filterMode = "all";

    // =========================================================
    // SMS VARIABLES
    // =========================================================

    private String pendingSmsPhone;
    private String pendingSmsMessage;

    private boolean waitingForSmsPermission = false;
    private boolean waitingForPhonePermission = false;

    // =========================================================
    // NOTIFICATION PERMISSION
    // =========================================================

    private final ActivityResultLauncher<String>
            notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        // Notification permission is optional.
                    }
            );

    // =========================================================
    // SMS PERMISSION
    // =========================================================

    private final ActivityResultLauncher<String>
            smsPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {

                        if (granted) {

                            if (waitingForSmsPermission) {

                                waitingForSmsPermission = false;

                                requestPhonePermissionIfNeeded();
                            }

                        } else {

                            waitingForSmsPermission = false;

                            Toast.makeText(
                                    this,
                                    "SMS permission is required to send the routine.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    // =========================================================
    // PHONE PERMISSION
    // =========================================================

    private final ActivityResultLauncher<String>
            phonePermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {

                        if (granted) {

                            waitingForPhonePermission = false;

                            showSimSelection();

                        } else {

                            waitingForPhonePermission = false;

                            Toast.makeText(
                                    this,
                                    "Phone permission is required to select the SIM.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    // =========================================================
    // GESTURE VARIABLES
    // =========================================================

    private static final float SWIPE_DISTANCE_DP = 70f;

    private float downRawX;
    private float downRawY;

    private boolean trackingSwipe = false;
    private boolean swiping = false;

    private float swipeDistancePx;
    private int touchSlopPx;

    // =========================================================
    // ON CREATE
    // =========================================================

    @Override
    protected void onCreate(Bundle b) {

        super.onCreate(b);

        setContentView(
                R.layout.activity_tasks_routines
        );

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        // =====================================================
        // FIND VIEWS
        // =====================================================

        list =
                findViewById(
                        R.id.lvTasks
                );

        emptyContainer =
                findViewById(
                        R.id.emptyContainer
                );

        pendingCountText =
                findViewById(
                        R.id.pendingCountText
                );

        completedCountText =
                findViewById(
                        R.id.completedCountText
                );

        chipAll =
                findViewById(
                        R.id.chipAll
                );

        chipPending =
                findViewById(
                        R.id.chipPending
                );

        chipCompleted =
                findViewById(
                        R.id.chipCompleted
                );

        // =====================================================
        // FILTER CHIPS
        // =====================================================

        AnimUtils.bounceClick(chipAll);
        AnimUtils.bounceClick(chipPending);
        AnimUtils.bounceClick(chipCompleted);

        chipAll.setOnClickListener(v -> {

            filterMode = "all";

            updateChipStyles();

            load();
        });

        chipPending.setOnClickListener(v -> {

            filterMode = "pending";

            updateChipStyles();

            load();
        });

        chipCompleted.setOnClickListener(v -> {

            filterMode = "completed";

            updateChipStyles();

            load();
        });

        updateChipStyles();

        // =====================================================
        // BACK
        // =====================================================

        findViewById(R.id.btnBack)
                .setOnClickListener(
                        v -> finish()
                );

        // =====================================================
        // ADD ROUTINE
        // =====================================================

        findViewById(R.id.fabAdd)
                .setOnClickListener(
                        v -> showTask(null)
                );

        findViewById(R.id.emptyAddButton)
                .setOnClickListener(
                        v -> showTask(null)
                );

        AnimUtils.bounceClick(
                findViewById(R.id.fabAdd)
        );

        AnimUtils.bounceClick(
                findViewById(R.id.emptyAddButton)
        );

        AnimUtils.popIn(
                findViewById(R.id.fabAdd)
        );

        AnimUtils.fadeIn(
                findViewById(R.id.headerContainer)
        );

        // =====================================================
        // NOTIFICATIONS
        // =====================================================

        requestNotificationPermissionIfNeeded();

        // =====================================================
        // BOTTOM NAVIGATION
        // =====================================================

        View bottomNavigation =
                findViewById(
                        R.id.bottomNavigation
                );

        View navHome =
                bottomNavigation.findViewById(
                        R.id.navHome
                );

        View navAddPet =
                bottomNavigation.findViewById(
                        R.id.navAddPet
                );

        View navRoutines =
                bottomNavigation.findViewById(
                        R.id.navRoutines
                );

        View navExpenses =
                bottomNavigation.findViewById(
                        R.id.navExpenses
                );

        View navProfile =
                bottomNavigation.findViewById(
                        R.id.navProfile
                );

        navHome.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            TasksRoutinesActivity.this,
                            HomeActivity.class
                    );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        navAddPet.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            TasksRoutinesActivity.this,
                            MyPetsActivity.class
                    )
            );
        });

        navRoutines.setOnClickListener(v -> {
            // Already on routines screen.
        });

        navExpenses.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            this,
                            ExpensesActivity.class
                    )
            );
        });

        navProfile.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            this,
                            ProfileActivity.class
                    )
            );
        });

        // =====================================================
        // ITEM CLICK
        // =====================================================

        list.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (
                            position >= 0 &&
                                    position < tasks.size()
                    ) {

                        showTask(
                                tasks.get(position)
                        );
                    }
                }
        );

        // =====================================================
        // LONG PRESS
        // =====================================================

        list.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    if (
                            position >= 0 &&
                                    position < tasks.size()
                    ) {

                        taskMenu(
                                tasks.get(position)
                        );
                    }

                    return true;
                }
        );

        // =====================================================
        // GESTURES
        // =====================================================

        setupGestureControls();
    }

    // =========================================================
    // CHIP STYLES
    // =========================================================

    private void updateChipStyles() {

        chipAll.setBackgroundResource(
                filterMode.equals("all")
                        ? R.drawable.chip_filter_selected
                        : R.drawable.chip_filter_unselected
        );

        chipAll.setTextColor(
                filterMode.equals("all")
                        ? getColor(R.color.white)
                        : getColor(R.color.text_secondary)
        );

        chipPending.setBackgroundResource(
                filterMode.equals("pending")
                        ? R.drawable.chip_filter_selected
                        : R.drawable.chip_filter_unselected
        );

        chipPending.setTextColor(
                filterMode.equals("pending")
                        ? getColor(R.color.white)
                        : getColor(R.color.text_secondary)
        );

        chipCompleted.setBackgroundResource(
                filterMode.equals("completed")
                        ? R.drawable.chip_filter_selected
                        : R.drawable.chip_filter_unselected
        );

        chipCompleted.setTextColor(
                filterMode.equals("completed")
                        ? getColor(R.color.white)
                        : getColor(R.color.text_secondary)
        );
    }

    // =========================================================
    // NOTIFICATION PERMISSION
    // =========================================================

    private void requestNotificationPermissionIfNeeded() {

        if (Build.VERSION.SDK_INT < 33) {
            return;
        }

        if (
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                )
                        != PackageManager.PERMISSION_GRANTED
        ) {

            notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
            );
        }
    }

    // =========================================================
    // GESTURE SETUP
    // =========================================================

    private void setupGestureControls() {

        swipeDistancePx =
                SWIPE_DISTANCE_DP *
                        getResources()
                                .getDisplayMetrics()
                                .density;

        touchSlopPx =
                ViewConfiguration
                        .get(this)
                        .getScaledTouchSlop();
    }

    @Override
    public boolean dispatchTouchEvent(
            MotionEvent ev
    ) {

        if (handleSwipeTouch(ev)) {
            return true;
        }

        return super.dispatchTouchEvent(ev);
    }

    private boolean handleSwipeTouch(
            MotionEvent ev
    ) {

        if (list == null) {
            return false;
        }

        switch (ev.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:

                swiping = false;

                Rect rect = new Rect();

                trackingSwipe =
                        list.getVisibility() ==
                                View.VISIBLE
                                &&
                                list.getGlobalVisibleRect(
                                        rect
                                )
                                &&
                                rect.contains(
                                        (int) ev.getRawX(),
                                        (int) ev.getRawY()
                                );

                downRawX =
                        ev.getRawX();

                downRawY =
                        ev.getRawY();

                return false;

            case MotionEvent.ACTION_MOVE:

                if (!trackingSwipe) {
                    return false;
                }

                if (swiping) {
                    return true;
                }

                float dx =
                        ev.getRawX() -
                                downRawX;

                float dy =
                        ev.getRawY() -
                                downRawY;

                if (
                        Math.abs(dx) >
                                touchSlopPx * 2
                                &&
                                Math.abs(dx) >
                                        Math.abs(dy) * 1.5f
                ) {

                    swiping = true;

                    MotionEvent cancel =
                            MotionEvent.obtain(ev);

                    cancel.setAction(
                            MotionEvent.ACTION_CANCEL
                    );

                    super.dispatchTouchEvent(
                            cancel
                    );

                    cancel.recycle();

                    return true;
                }

                return false;

            case MotionEvent.ACTION_UP:

                boolean wasSwiping =
                        trackingSwipe &&
                                swiping;

                trackingSwipe = false;
                swiping = false;

                if (!wasSwiping) {
                    return false;
                }

                float deltaX =
                        ev.getRawX() -
                                downRawX;

                if (
                        Math.abs(deltaX) >=
                                swipeDistancePx
                ) {

                    int[] location =
                            new int[2];

                    list.getLocationOnScreen(
                            location
                    );

                    int position =
                            list.pointToPosition(
                                    (int)
                                            (
                                                    downRawX -
                                                            location[0]
                                            ),
                                    (int)
                                            (
                                                    downRawY -
                                                            location[1]
                                            )
                            );

                    if (
                            position !=
                                    ListView.INVALID_POSITION
                                    &&
                                    position >= 0
                                    &&
                                    position < tasks.size()
                    ) {

                        handleSwipe(
                                tasks.get(position),
                                deltaX > 0
                        );
                    }
                }

                return true;

            case MotionEvent.ACTION_CANCEL:

                trackingSwipe = false;
                swiping = false;

                return false;

            default:

                return false;
        }
    }

    // =========================================================
    // SWIPE ACTION
    // =========================================================

    private void handleSwipe(
            Task task,
            boolean swipeRight
    ) {

        // RIGHT = MARK DONE / PENDING
        if (swipeRight) {

            boolean newStatus =
                    !task.isCompleted();

            db.setTaskDone(
                    task.getId(),
                    session.getUserId(),
                    newStatus
            );

            task.setCompleted(
                    newStatus
            );

            if (newStatus) {

                ReminderScheduler.cancel(
                        this,
                        task
                );

            } else {

                ReminderScheduler.schedule(
                        this,
                        task
                );
            }

            Toast.makeText(
                    this,
                    newStatus
                            ? "Routine marked done"
                            : "Routine marked pending",
                    Toast.LENGTH_SHORT
            ).show();

            load();

            return;
        }

        // LEFT = EDIT
        showTask(task);
    }

    // =========================================================
    // RESUME
    // =========================================================

    @Override
    protected void onResume() {

        super.onResume();

        load();
    }

    // =========================================================
    // LOAD ROUTINES
    // =========================================================

    private void load() {

        List<Task> allTasks =
                db.getTasks(
                        session.getUserId()
                );

        int pendingCount = 0;
        int completedCount = 0;

        for (Task t : allTasks) {

            if (t.isCompleted()) {
                completedCount++;
            } else {
                pendingCount++;
            }
        }

        pendingCountText.setText(
                String.valueOf(
                        pendingCount
                )
        );

        completedCountText.setText(
                String.valueOf(
                        completedCount
                )
        );

        tasks.clear();

        for (Task t : allTasks) {

            if (
                    filterMode.equals("pending")
                            &&
                            t.isCompleted()
            ) {
                continue;
            }

            if (
                    filterMode.equals("completed")
                            &&
                            !t.isCompleted()
            ) {
                continue;
            }

            tasks.add(t);
        }

        adapter =
                new TaskListAdapter(
                        this,
                        tasks
                );

        list.setAdapter(adapter);

        list.scheduleLayoutAnimation();

        boolean isEmpty =
                tasks.isEmpty();

        emptyContainer.setVisibility(
                isEmpty
                        ? View.VISIBLE
                        : View.GONE
        );

        list.setVisibility(
                isEmpty
                        ? View.GONE
                        : View.VISIBLE
        );
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    private void logout() {

        session.logout();

        Intent intent =
                new Intent(
                        this,
                        WelcomeActivity.class
                );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    // =========================================================
    // TASK MENU
    // =========================================================

    private void taskMenu(Task t) {

        new AlertDialog.Builder(this)

                .setTitle(
                        t.getTitle()
                )

                .setItems(
                        new String[]{

                                t.isCompleted()
                                        ? "Mark pending"
                                        : "Mark done",

                                "Edit",

                                "Delegate by SMS",

                                "Delete"

                        },

                        (dialog, which) -> {

                            // =================================
                            // MARK DONE / PENDING
                            // =================================

                            if (which == 0) {

                                boolean newStatus =
                                        !t.isCompleted();

                                db.setTaskDone(
                                        t.getId(),
                                        session.getUserId(),
                                        newStatus
                                );

                                t.setCompleted(
                                        newStatus
                                );

                                if (newStatus) {

                                    ReminderScheduler.cancel(
                                            this,
                                            t
                                    );

                                } else {

                                    ReminderScheduler.schedule(
                                            this,
                                            t
                                    );
                                }

                                load();
                            }

                            // =================================
                            // EDIT
                            // =================================

                            else if (which == 1) {

                                showTask(t);
                            }

                            // =================================
                            // DELEGATE SMS
                            // =================================

                            else if (which == 2) {

                                delegate(t);
                            }

                            // =================================
                            // DELETE
                            // =================================

                            else {

                                ReminderScheduler.cancel(
                                        this,
                                        t
                                );

                                db.deleteTask(
                                        t.getId(),
                                        session.getUserId()
                                );

                                load();
                            }
                        }
                )

                .show();
    }

    // =========================================================
    // CREATE / EDIT ROUTINE
    // =========================================================

    private void showTask(Task old) {

        View v =
                getLayoutInflater()
                        .inflate(
                                R.layout.dialog_add_task,
                                null
                        );

        EditText title =
                v.findViewById(
                        R.id.etTaskTitle
                );

        EditText desc =
                v.findViewById(
                        R.id.etTaskDesc
                );

        EditText date =
                v.findViewById(
                        R.id.etTaskDate
                );

        EditText time =
                v.findViewById(
                        R.id.etTaskTime
                );

        Spinner repeatSpinner =
                v.findViewById(
                        R.id.etTaskRepeat
                );

        ArrayAdapter<String>
                repeatAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout
                                .simple_spinner_dropdown_item,
                        new String[]{
                                "None",
                                "Daily",
                                "Weekly"
                        }
                );

        repeatSpinner.setAdapter(
                repeatAdapter
        );

        // =============================================
        // LOAD OLD ROUTINE
        // =============================================

        if (old != null) {

            title.setText(
                    old.getTitle()
            );

            desc.setText(
                    old.getDescription()
            );

            date.setText(
                    old.getDate()
            );

            time.setText(
                    old.getTime()
            );

            String rt =
                    old.getRepeatType();

            if ("daily".equals(rt)) {

                repeatSpinner.setSelection(1);

            } else if ("weekly".equals(rt)) {

                repeatSpinner.setSelection(2);

            } else {

                repeatSpinner.setSelection(0);
            }
        }

        // =============================================
        // DATE PICKER
        // =============================================

        date.setOnClickListener(v2 -> {

            Calendar initial =
                    Calendar.getInstance();

            try {

                String existing =
                        date.getText()
                                .toString()
                                .trim();

                if (!existing.isEmpty()) {

                    initial.setTime(
                            ReminderScheduler
                                    .DATE_FORMAT
                                    .parse(existing)
                    );
                }

            } catch (Exception ignored) {
            }

            new DatePickerDialog(
                    this,
                    (picker,
                     year,
                     month,
                     dayOfMonth) -> {

                        Calendar picked =
                                Calendar.getInstance();

                        picked.set(
                                year,
                                month,
                                dayOfMonth
                        );

                        date.setText(
                                ReminderScheduler
                                        .DATE_FORMAT
                                        .format(
                                                picked.getTime()
                                        )
                        );
                    },
                    initial.get(
                            Calendar.YEAR
                    ),
                    initial.get(
                            Calendar.MONTH
                    ),
                    initial.get(
                            Calendar.DAY_OF_MONTH
                    )
            ).show();
        });

        // =============================================
        // TIME PICKER
        // =============================================

        time.setOnClickListener(v2 -> {

            Calendar initial =
                    Calendar.getInstance();

            try {

                String existing =
                        time.getText()
                                .toString()
                                .trim();

                if (!existing.isEmpty()) {

                    initial.setTime(
                            ReminderScheduler
                                    .TIME_FORMAT
                                    .parse(existing)
                    );
                }

            } catch (Exception ignored) {
            }

            new TimePickerDialog(
                    this,
                    (picker,
                     hourOfDay,
                     minute) -> {

                        Calendar picked =
                                Calendar.getInstance();

                        picked.set(
                                Calendar.HOUR_OF_DAY,
                                hourOfDay
                        );

                        picked.set(
                                Calendar.MINUTE,
                                minute
                        );

                        time.setText(
                                ReminderScheduler
                                        .TIME_FORMAT
                                        .format(
                                                picked.getTime()
                                        )
                        );
                    },
                    initial.get(
                            Calendar.HOUR_OF_DAY
                    ),
                    initial.get(
                            Calendar.MINUTE
                    ),
                    false
            ).show();
        });

        // =============================================
        // DIALOG
        // =============================================

        AlertDialog dlg =
                new AlertDialog.Builder(this)

                        .setTitle(
                                old == null
                                        ? "New care routine"
                                        : "Edit care routine"
                        )

                        .setView(v)

                        .setNegativeButton(
                                "Cancel",
                                null
                        )

                        .setPositiveButton(
                                old == null
                                        ? "Add"
                                        : "Save",
                                null
                        )

                        .create();

        dlg.setOnShowListener(x -> {

            Button positive =
                    dlg.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    );

            positive.setOnClickListener(
                    y -> {

                        String titleText =
                                title.getText()
                                        .toString()
                                        .trim();

                        if (titleText.isEmpty()) {

                            title.setError(
                                    "Title required"
                            );

                            return;
                        }

                        String repeatSelection =
                                repeatSpinner
                                        .getSelectedItem()
                                        .toString();

                        String repeatType =
                                repeatSelection.equals(
                                        "Daily"
                                )
                                        ? "daily"
                                        : repeatSelection.equals(
                                        "Weekly"
                                )
                                        ? "weekly"
                                        : "none";

                        Task t;

                        // =================================
                        // NEW TASK
                        // =================================

                        if (old == null) {

                            t = new Task(
                                    0,
                                    session.getUserId(),
                                    titleText,
                                    desc.getText()
                                            .toString()
                                            .trim(),
                                    date.getText()
                                            .toString()
                                            .trim(),
                                    time.getText()
                                            .toString()
                                            .trim(),
                                    false
                            );

                        } else {

                            // =============================
                            // UPDATE TASK
                            // =============================

                            t = old;

                            t.setTitle(
                                    titleText
                            );

                            t.setDescription(
                                    desc.getText()
                                            .toString()
                                            .trim()
                            );

                            t.setDate(
                                    date.getText()
                                            .toString()
                                            .trim()
                            );

                            t.setTime(
                                    time.getText()
                                            .toString()
                                            .trim()
                            );
                        }

                        t.setRepeatType(
                                repeatType
                        );

                        // =================================
                        // SAVE DATABASE
                        // =================================

                        if (old == null) {

                            long newId =
                                    db.addTask(t);

                            t.setId(
                                    (int) newId
                            );

                        } else {

                            db.updateTask(t);
                        }

                        // =================================
                        // REMINDER
                        // =================================

                        if (t.isCompleted()) {

                            ReminderScheduler.cancel(
                                    this,
                                    t
                            );

                        } else {

                            ReminderScheduler.schedule(
                                    this,
                                    t
                            );
                        }

                        dlg.dismiss();

                        load();
                    }
            );
        });

        dlg.show();
    }

    // =========================================================
    // DELEGATE ROUTINE
    // =========================================================

    private void delegate(Task t) {

        if (
                !getPackageManager()
                        .hasSystemFeature(
                                PackageManager.FEATURE_TELEPHONY
                        )
        ) {

            Toast.makeText(
                    this,
                    "This device does not support SMS.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        final EditText input =
                new EditText(this);

        input.setHint(
                "e.g. 98XXXXXXXX"
        );

        input.setInputType(
                InputType.TYPE_CLASS_PHONE
        );

        int padding =
                (int) (
                        20 *
                                getResources()
                                        .getDisplayMetrics()
                                        .density
                );

        input.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle(
                                "Delegate Routine"
                        )

                        .setMessage(
                                "Enter the caretaker's phone number."
                        )

                        .setView(input)

                        .setNegativeButton(
                                "Cancel",
                                null
                        )

                        .setPositiveButton(
                                "Continue",
                                null
                        )

                        .create();

        dialog.setOnShowListener(
                ignored -> {

                    Button continueButton =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );

                    continueButton.setOnClickListener(
                            view -> {

                                String phone =
                                        input.getText()
                                                .toString()
                                                .trim();

                                if (phone.isEmpty()) {

                                    input.setError(
                                            "Phone number required"
                                    );

                                    return;
                                }

                                if (phone.length() < 7) {

                                    input.setError(
                                            "Enter a valid phone number"
                                    );

                                    return;
                                }

                                String message =
                                        createRoutineSms(t);

                                pendingSmsPhone =
                                        phone;

                                pendingSmsMessage =
                                        message;

                                dialog.dismiss();

                                startSmsSending();
                            }
                    );
                }
        );

        dialog.show();
    }

    // =========================================================
    // CREATE SMS MESSAGE
    // =========================================================

    private String createRoutineSms(Task t) {

        StringBuilder message =
                new StringBuilder();

        message.append(
                "PetCare Routine Delegation\n"
        );

        message.append(
                "--------------------------\n"
        );

        message.append(
                "Routine: "
        );

        message.append(
                safeText(
                        t.getTitle()
                )
        );

        message.append("\n");

        if (
                t.getDescription() != null
                        &&
                        !t.getDescription()
                                .trim()
                                .isEmpty()
        ) {

            message.append(
                    "Details: "
            );

            message.append(
                    t.getDescription()
            );

            message.append("\n");
        }

        message.append(
                "Date: "
        );

        message.append(
                safeText(
                        t.getDate()
                )
        );

        message.append("\n");

        message.append(
                "Time: "
        );

        message.append(
                safeText(
                        t.getTime()
                )
        );

        message.append("\n");

        if (
                t.getRepeatType() != null
                        &&
                        !t.getRepeatType()
                                .equals("none")
        ) {

            message.append(
                    "Repeat: "
            );

            message.append(
                    t.getRepeatType()
            );

            message.append("\n");
        }

        message.append("\n");

        message.append(
                "Please take care of this pet routine."
        );

        return message.toString();
    }

    private String safeText(String value) {

        if (
                value == null
                        ||
                        value.trim().isEmpty()
        ) {

            return "Not specified";
        }

        return value.trim();
    }

    // =========================================================
    // START SMS
    // =========================================================

    private void startSmsSending() {

        if (
                pendingSmsPhone == null
                        ||
                        pendingSmsPhone.isEmpty()
        ) {

            Toast.makeText(
                    this,
                    "Phone number is missing.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (
                pendingSmsMessage == null
                        ||
                        pendingSmsMessage.isEmpty()
        ) {

            Toast.makeText(
                    this,
                    "SMS message is empty.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // =============================================
        // SEND SMS PERMISSION
        // =============================================

        if (
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.SEND_SMS
                )
                        != PackageManager.PERMISSION_GRANTED
        ) {

            waitingForSmsPermission = true;

            smsPermissionLauncher.launch(
                    Manifest.permission.SEND_SMS
            );

            return;
        }

        requestPhonePermissionIfNeeded();
    }

    // =========================================================
    // REQUEST PHONE PERMISSION
    // =========================================================

    private void requestPhonePermissionIfNeeded() {

        if (Build.VERSION.SDK_INT < 23) {

            showSimSelection();

            return;
        }

        if (
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_PHONE_STATE
                )
                        != PackageManager.PERMISSION_GRANTED
        ) {

            waitingForPhonePermission = true;

            phonePermissionLauncher.launch(
                    Manifest.permission.READ_PHONE_STATE
            );

            return;
        }

        showSimSelection();
    }

    // =========================================================
    // SHOW SIM SELECTION
    // =========================================================

    private void showSimSelection() {

        try {

            if (
                    Build.VERSION.SDK_INT >= 23
                            &&
                            ContextCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.READ_PHONE_STATE
                            )
                                    != PackageManager.PERMISSION_GRANTED
            ) {

                Toast.makeText(
                        this,
                        "Phone permission is required to select a SIM.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            // =================================================
            // FIXED:
            // Use SubscriptionManager.from(this)
            // instead of SUBSCRIPTION_SERVICE.
            // =================================================

            SubscriptionManager manager =
                    SubscriptionManager.from(this);

            if (manager == null) {

                sendWithDefaultSmsManager();

                return;
            }

            List<SubscriptionInfo>
                    subscriptions =
                    manager.getActiveSubscriptionInfoList();

            // =================================================
            // NO SIM
            // =================================================

            if (
                    subscriptions == null
                            ||
                            subscriptions.isEmpty()
            ) {

                Toast.makeText(
                        this,
                        "No active SIM was detected.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            // =================================================
            // ONE SIM
            // =================================================

            if (subscriptions.size() == 1) {

                SubscriptionInfo info =
                        subscriptions.get(0);

                sendUsingSim(
                        info.getSubscriptionId()
                );

                return;
            }

            // =================================================
            // MULTIPLE SIMS
            // =================================================

            String[] simNames =
                    new String[
                            subscriptions.size()
                            ];

            for (
                    int i = 0;
                    i < subscriptions.size();
                    i++
            ) {

                SubscriptionInfo info =
                        subscriptions.get(i);

                CharSequence carrier =
                        info.getCarrierName();

                String carrierName =
                        carrier == null
                                ||
                                carrier.toString()
                                        .trim()
                                        .isEmpty()
                                ? "SIM"
                                : carrier.toString();

                int slot =
                        info.getSimSlotIndex() + 1;

                simNames[i] =
                        carrierName
                                +
                                " — SIM "
                                +
                                slot;
            }

            new AlertDialog.Builder(this)

                    .setTitle(
                            "Choose SIM"
                    )

                    .setItems(
                            simNames,
                            (dialog, which) -> {

                                if (
                                        which >= 0
                                                &&
                                                which <
                                                        subscriptions.size()
                                ) {

                                    SubscriptionInfo selected =
                                            subscriptions.get(
                                                    which
                                            );

                                    sendUsingSim(
                                            selected
                                                    .getSubscriptionId()
                                    );
                                }
                            }
                    )

                    .setNegativeButton(
                            "Cancel",
                            null
                    )

                    .show();

        } catch (SecurityException e) {

            Toast.makeText(
                    this,
                    "Permission is required to access SIM information.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to read SIM information: "
                            + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =========================================================
    // SEND USING SELECTED SIM
    // =========================================================

    private void sendUsingSim(
            int subscriptionId
    ) {

        if (
                pendingSmsPhone == null
                        ||
                        pendingSmsMessage == null
        ) {

            Toast.makeText(
                    this,
                    "SMS information is missing.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            SmsManager smsManager =
                    SmsManager.getSmsManagerForSubscriptionId(
                            subscriptionId
                    );

            ArrayList<String> parts =
                    smsManager.divideMessage(
                            pendingSmsMessage
                    );

            if (
                    parts == null
                            ||
                            parts.isEmpty()
            ) {

                Toast.makeText(
                        this,
                        "Unable to create SMS.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (parts.size() == 1) {

                smsManager.sendTextMessage(
                        pendingSmsPhone,
                        null,
                        pendingSmsMessage,
                        null,
                        null
                );

            } else {

                smsManager.sendMultipartTextMessage(
                        pendingSmsPhone,
                        null,
                        parts,
                        null,
                        null
                );
            }

            Toast.makeText(
                    this,
                    "Routine SMS sent successfully.",
                    Toast.LENGTH_LONG
            ).show();

            clearPendingSms();

        } catch (SecurityException e) {

            Toast.makeText(
                    this,
                    "SMS permission was denied.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Failed to send SMS: "
                            + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =========================================================
    // DEFAULT SMS FALLBACK
    // =========================================================

    private void sendWithDefaultSmsManager() {

        if (
                pendingSmsPhone == null
                        ||
                        pendingSmsMessage == null
        ) {

            return;
        }

        try {

            SmsManager smsManager =
                    SmsManager.getDefault();

            ArrayList<String> parts =
                    smsManager.divideMessage(
                            pendingSmsMessage
                    );

            if (parts.size() == 1) {

                smsManager.sendTextMessage(
                        pendingSmsPhone,
                        null,
                        pendingSmsMessage,
                        null,
                        null
                );

            } else {

                smsManager.sendMultipartTextMessage(
                        pendingSmsPhone,
                        null,
                        parts,
                        null,
                        null
                );
            }

            Toast.makeText(
                    this,
                    "Routine SMS sent successfully.",
                    Toast.LENGTH_LONG
            ).show();

            clearPendingSms();

        } catch (SecurityException e) {

            Toast.makeText(
                    this,
                    "SMS permission is required.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "SMS could not be sent: "
                            + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =========================================================
    // CLEAR SMS DATA
    // =========================================================

    private void clearPendingSms() {

        pendingSmsPhone = null;
        pendingSmsMessage = null;

        waitingForSmsPermission = false;
        waitingForPhonePermission = false;
    }
}