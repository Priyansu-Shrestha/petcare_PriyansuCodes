package com.example.petcare;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ExpensesActivity extends AppCompatActivity {

    public static final String EXTRA_FILTER_PET_ID = "extra_filter_pet_id";
    public static final String EXTRA_FILTER_PET_NAME = "extra_filter_pet_name";

    private DatabaseHelper db;
    private SessionManager session;

    private ListView list;
    private TextView emptyText;
    private TextView totalText;
    private TextView monthText;

    private final List<Expense> expenses = new ArrayList<>();
    private List<Pet> pets = new ArrayList<>();

    private int filterPetId = -1;
    private String filterPetName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_expenses);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        filterPetId = getIntent().getIntExtra(EXTRA_FILTER_PET_ID, -1);
        filterPetName = getIntent().getStringExtra(EXTRA_FILTER_PET_NAME);

        list = findViewById(R.id.lvExpenses);
        emptyText = findViewById(R.id.emptyExpensesText);
        totalText = findViewById(R.id.totalExpenseText);
        monthText = findViewById(R.id.monthExpenseText);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        View fab = findViewById(R.id.fabAddExpense);
        fab.setOnClickListener(v -> showExpenseDialog(null));
        AnimUtils.bounceClick(fab);
        AnimUtils.popIn(fab);

        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position < expenses.size()) {
                showExpenseDialog(expenses.get(position));
            }
        });

        list.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < expenses.size()) {
                confirmDelete(expenses.get(position));
            }
            return true;
        });

        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent i = new Intent(this, HomeActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });

        findViewById(R.id.navAddPet).setOnClickListener(v ->
                startActivity(new Intent(this, MyPetsActivity.class))
        );

        findViewById(R.id.navRoutines).setOnClickListener(v ->
                startActivity(new Intent(this, TasksRoutinesActivity.class))
        );

        findViewById(R.id.navProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {

        pets = db.getPets(session.getUserId());

        expenses.clear();

        if (filterPetId != -1) {
            expenses.addAll(db.getExpensesByPet(session.getUserId(), filterPetId));
        } else {
            expenses.addAll(db.getExpenses(session.getUserId()));
        }

        list.setAdapter(new ExpenseListAdapter(this, expenses));
        list.scheduleLayoutAnimation();

        boolean isEmpty = expenses.isEmpty();
        emptyText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        emptyText.setText(
                filterPetId != -1
                        ? "No expenses logged for " + filterPetName + " yet."
                        : "No expenses logged yet. Tap + to add one."
        );

        list.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        double total = filterPetId != -1
                ? db.getTotalExpensesByPet(session.getUserId(), filterPetId)
                : db.getTotalExpenses(session.getUserId());

        totalText.setText(String.format(Locale.US, "Rs. %.2f", total));

        String monthPrefix = new SimpleDateFormat("MMM yyyy", Locale.US)
                .format(Calendar.getInstance().getTime());

        double month = db.getMonthExpenses(session.getUserId(), monthPrefix);
        monthText.setText(String.format(Locale.US, "Rs. %.2f", month));
    }

    private void showExpenseDialog(Expense old) {

        View v = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);

        EditText title = v.findViewById(R.id.etExpenseTitle);
        EditText amount = v.findViewById(R.id.etExpenseAmount);
        EditText date = v.findViewById(R.id.etExpenseDate);
        EditText notes = v.findViewById(R.id.etExpenseNotes);
        Spinner categorySpinner = v.findViewById(R.id.etExpenseCategory);
        Spinner petSpinner = v.findViewById(R.id.etExpensePet);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Food", "Vet", "Grooming", "Toys", "Medication", "Other"}
        );
        categorySpinner.setAdapter(categoryAdapter);

        List<String> petNames = new ArrayList<>();
        petNames.add("General (no specific pet)");
        for (Pet p : pets) {
            petNames.add(p.getName());
        }

        ArrayAdapter<String> petAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, petNames
        );
        petSpinner.setAdapter(petAdapter);

        date.setText(
                new SimpleDateFormat("dd MMM yyyy", Locale.US).format(Calendar.getInstance().getTime())
        );

        if (old != null) {

            title.setText(old.getTitle());
            amount.setText(String.valueOf(old.getAmount()));
            date.setText(old.getDate());
            notes.setText(old.getNotes());

            int catPos = categoryAdapter.getPosition(old.getCategory());
            if (catPos >= 0) {
                categorySpinner.setSelection(catPos);
            }

            for (int i = 0; i < pets.size(); i++) {
                if (pets.get(i).getId() == old.getPetId()) {
                    petSpinner.setSelection(i + 1);
                    break;
                }
            }

        } else if (filterPetId != -1) {

            for (int i = 0; i < pets.size(); i++) {
                if (pets.get(i).getId() == filterPetId) {
                    petSpinner.setSelection(i + 1);
                    break;
                }
            }
        }

        date.setOnClickListener(v2 -> {

            Calendar cal = Calendar.getInstance();

            new DatePickerDialog(
                    this,
                    (picker, year, month, day) -> {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, day);
                        date.setText(
                                new SimpleDateFormat("dd MMM yyyy", Locale.US).format(picked.getTime())
                        );
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(old == null ? "Add Expense" : "Edit Expense")
                .setView(v)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(old == null ? "Add" : "Save", null)
                .create();

        dlg.setOnShowListener(x -> {

            dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(y -> {

                String titleText = title.getText().toString().trim();
                String amountText = amount.getText().toString().trim();

                if (TextUtils.isEmpty(titleText)) {
                    title.setError("Required");
                    return;
                }

                double amountValue;

                try {
                    amountValue = Double.parseDouble(amountText);
                } catch (NumberFormatException e) {
                    amount.setError("Enter a valid amount");
                    return;
                }

                String category = categorySpinner.getSelectedItem().toString();
                String dateText = date.getText().toString().trim();
                String notesText = notes.getText().toString().trim();

                int petPosition = petSpinner.getSelectedItemPosition();
                int petId = petPosition == 0 ? 0 : pets.get(petPosition - 1).getId();

                if (old == null) {

                    db.addExpense(
                            session.getUserId(), petId, titleText,
                            amountValue, category, dateText, notesText
                    );

                } else {

                    db.updateExpense(
                            old.getId(), petId, titleText,
                            amountValue, category, dateText, notesText
                    );
                }

                dlg.dismiss();
                load();
            });
        });

        dlg.show();
    }

    private void confirmDelete(Expense e) {

        new AlertDialog.Builder(this)
                .setTitle("Delete expense")
                .setMessage("Delete \"" + e.getTitle() + "\"?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteExpense(e.getId());
                    load();
                    Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}