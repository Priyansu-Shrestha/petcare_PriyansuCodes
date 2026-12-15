package com.example.petcare;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "petcare.db";
    private static final int DATABASE_VERSION = 10;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // =========================================================
    // DATABASE CREATION
    // =========================================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        // USERS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "email TEXT UNIQUE NOT NULL, " +
                        "password TEXT NOT NULL, " +
                        "phone TEXT, " +
                        "photo_path TEXT" +
                        ")"
        );

        // PETS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS pets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "breed TEXT, " +
                        "type TEXT, " +
                        "age TEXT, " +
                        "gender TEXT, " +
                        "weight TEXT, " +
                        "notes TEXT, " +
                        "photo_path TEXT, " +
                        "favorite_food TEXT, " +
                        "allergies TEXT" +
                        ")"
        );

        // ROUTINES / TASKS
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS tasks (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "description TEXT, " +
                        "date TEXT, " +
                        "time TEXT, " +
                        "is_completed INTEGER DEFAULT 0, " +
                        "repeat_type TEXT DEFAULT 'none'" +
                        ")"
        );

        // EXPENSES
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS expenses (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "pet_id INTEGER, " +
                        "title TEXT NOT NULL, " +
                        "amount REAL NOT NULL, " +
                        "category TEXT, " +
                        "date TEXT, " +
                        "notes TEXT" +
                        ")"
        );
    }

    // =========================================================
    // DATABASE UPGRADE
    // =========================================================

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {

        /*
         * Do not delete existing data.
         * Missing tables and columns are added safely.
         */

        createMissingTables(db);

        // USERS
        addColumnIfMissing(
                db,
                "users",
                "phone",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "users",
                "photo_path",
                "TEXT"
        );

        // PETS
        addColumnIfMissing(
                db,
                "pets",
                "breed",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "type",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "age",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "gender",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "weight",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "notes",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "photo_path",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "favorite_food",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "pets",
                "allergies",
                "TEXT"
        );

        // TASKS
        addColumnIfMissing(
                db,
                "tasks",
                "description",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "tasks",
                "date",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "tasks",
                "time",
                "TEXT"
        );

        addColumnIfMissing(
                db,
                "tasks",
                "is_completed",
                "INTEGER DEFAULT 0"
        );

        addColumnIfMissing(
                db,
                "tasks",
                "repeat_type",
                "TEXT DEFAULT 'none'"
        );
    }

    // =========================================================
    // CREATE MISSING TABLES
    // =========================================================

    private void createMissingTables(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "email TEXT UNIQUE NOT NULL, " +
                        "password TEXT NOT NULL, " +
                        "phone TEXT, " +
                        "photo_path TEXT" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS pets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "name TEXT NOT NULL, " +
                        "breed TEXT, " +
                        "type TEXT, " +
                        "age TEXT, " +
                        "gender TEXT, " +
                        "weight TEXT, " +
                        "notes TEXT, " +
                        "photo_path TEXT, " +
                        "favorite_food TEXT, " +
                        "allergies TEXT" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS tasks (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "description TEXT, " +
                        "date TEXT, " +
                        "time TEXT, " +
                        "is_completed INTEGER DEFAULT 0, " +
                        "repeat_type TEXT DEFAULT 'none'" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS expenses (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "pet_id INTEGER, " +
                        "title TEXT NOT NULL, " +
                        "amount REAL NOT NULL, " +
                        "category TEXT, " +
                        "date TEXT, " +
                        "notes TEXT" +
                        ")"
        );
    }

    // =========================================================
    // ADD COLUMN SAFELY
    // =========================================================

    private void addColumnIfMissing(
            SQLiteDatabase db,
            String table,
            String column,
            String definition
    ) {

        Cursor cursor = null;

        try {

            cursor = db.rawQuery(
                    "PRAGMA table_info(" + table + ")",
                    null
            );

            int nameIndex =
                    cursor.getColumnIndex("name");

            boolean exists = false;

            while (cursor.moveToNext()) {

                if (nameIndex >= 0) {

                    String existing =
                            cursor.getString(nameIndex);

                    if (column.equalsIgnoreCase(existing)) {
                        exists = true;
                        break;
                    }
                }
            }

            if (!exists) {

                db.execSQL(
                        "ALTER TABLE " +
                                table +
                                " ADD COLUMN " +
                                column +
                                " " +
                                definition
                );
            }

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    // =========================================================
    // USER
    // =========================================================

    public long registerUser(
            String name,
            String email,
            String password,
            String phone
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("name", name);
        values.put("email", email);
        values.put("password", PasswordUtils.hash(password));
        values.put("phone", phone);

        return db.insert(
                "users",
                null,
                values
        );
    }

    public boolean emailExists(String email) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"id"},
                "email=?",
                new String[]{email},
                null,
                null,
                null
        );

        boolean exists =
                cursor.moveToFirst();

        cursor.close();

        return exists;
    }

    public User loginUser(
            String email,
            String password
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        Cursor cursor = db.query(
                "users",
                null,
                "email=?",
                new String[]{email},
                null,
                null,
                null
        );

        User user = null;
        int upgradeUserId = -1;

        if (cursor.moveToFirst()) {

            String stored =
                    getStringOrEmpty(cursor, "password");

            boolean legacyPlainText =
                    !PasswordUtils.isHashed(stored);

            boolean matches = legacyPlainText
                    ? stored.equals(password)
                    : PasswordUtils.verify(password, stored);

            if (matches) {

                user = createUserFromCursor(cursor);

                if (legacyPlainText) {
                    upgradeUserId = user.getId();
                }
            }
        }

        cursor.close();

        // Old accounts used plain-text passwords: convert to a secure hash on first login
        if (upgradeUserId != -1) {

            ContentValues values =
                    new ContentValues();

            values.put("password", PasswordUtils.hash(password));

            db.update(
                    "users",
                    values,
                    "id=?",
                    new String[]{
                            String.valueOf(upgradeUserId)
                    }
            );
        }

        return user;
    }

    // Links a Firebase account to the local profile (pets, routines, expenses).
    // Matched by e-mail; created on first Firebase login.
    public User getOrCreateFirebaseUser(
            String name,
            String email,
            String phone
    ) {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        SQLiteDatabase db = getWritableDatabase();

        String cleanEmail =
                email.trim().toLowerCase();

        String cleanName =
                name == null
                        ? ""
                        : name.trim();

        String cleanPhone =
                phone == null
                        ? ""
                        : phone.trim();

        Cursor cursor = null;

        try {

            cursor = db.query(
                    "users",
                    null,
                    "LOWER(email)=?",
                    new String[]{cleanEmail},
                    null,
                    null,
                    null
            );

            // =====================================================
            // EXISTING LOCAL USER
            // =====================================================

            if (cursor.moveToFirst()) {

                int userId =
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        );

                String localName =
                        getStringOrEmpty(
                                cursor,
                                "name"
                        );

                String localPhone =
                        getStringOrEmpty(
                                cursor,
                                "phone"
                        );

                ContentValues updateValues =
                        new ContentValues();

                // Only fill missing values.
                if (localName.isEmpty()
                        && !cleanName.isEmpty()) {

                    updateValues.put(
                            "name",
                            cleanName
                    );
                }

                if (localPhone.isEmpty()
                        && !cleanPhone.isEmpty()) {

                    updateValues.put(
                            "phone",
                            cleanPhone
                    );
                }

                if (updateValues.size() > 0) {

                    db.update(
                            "users",
                            updateValues,
                            "id=?",
                            new String[]{
                                    String.valueOf(userId)
                            }
                    );
                }

                return getUserById(userId);
            }

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        // =========================================================
        // CREATE NEW LOCAL USER
        // =========================================================

        ContentValues values =
                new ContentValues();

        values.put(
                "name",
                cleanName.isEmpty()
                        ? "PetCare User"
                        : cleanName
        );

        values.put(
                "email",
                cleanEmail
        );

        /*
         * Firebase owns the real password.
         *
         * SQLite needs a value because your existing users table
         * requires the password column to be NOT NULL.
         *
         * This random hash is NOT the Firebase password.
         */
        values.put(
                "password",
                PasswordUtils.hash(
                        java.util.UUID.randomUUID().toString()
                )
        );

        values.put(
                "phone",
                cleanPhone
        );

        long newId =
                db.insert(
                        "users",
                        null,
                        values
                );

        if (newId == -1) {
            return null;
        }

        return getUserById(
                (int) newId
        );
    }

    // IMPORTANT:
    // There is only ONE getUserById() method.

    public User getUserById(int userId) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                null,
                "id=?",
                new String[]{
                        String.valueOf(userId)
                },
                null,
                null,
                null
        );

        User user = null;

        if (cursor.moveToFirst()) {

            user =
                    createUserFromCursor(cursor);
        }

        cursor.close();

        return user;
    }

    private User createUserFromCursor(
            Cursor cursor
    ) {

        int id =
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

        String name =
                getStringOrEmpty(cursor, "name");

        String email =
                getStringOrEmpty(cursor, "email");

        String password =
                getStringOrEmpty(cursor, "password");

        String phone =
                getStringOrEmpty(cursor, "phone");

        String photoPath =
                getNullableString(
                        cursor,
                        "photo_path"
                );

        return new User(
                id,
                name,
                email,
                password,
                phone,
                photoPath
        );
    }

    public int updateUserProfile(
            int userId,
            String name,
            String phone
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("name", name);
        values.put("phone", phone);

        return db.update(
                "users",
                values,
                "id=?",
                new String[]{
                        String.valueOf(userId)
                }
        );
    }

    public boolean updateUserPhoto(
            int userId,
            String photoPath
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("photo_path", photoPath);

        int result =
                db.update(
                        "users",
                        values,
                        "id=?",
                        new String[]{
                                String.valueOf(userId)
                        }
                );

        return result > 0;
    }

    public int resetPassword(
            String email,
            String newPassword
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("password", PasswordUtils.hash(newPassword));

        return db.update(
                "users",
                values,
                "email=?",
                new String[]{email}
        );
    }

    // =========================================================
    // PETS
    // =========================================================

    public long addPet(
            int userId,
            String name,
            String breed,
            String type,
            String age,
            String gender,
            String weight,
            String notes,
            String photoPath,
            String favoriteFood,
            String allergies
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("user_id", userId);
        values.put("name", name);
        values.put("breed", breed);
        values.put("type", type);
        values.put("age", age);
        values.put("gender", gender);
        values.put("weight", weight);
        values.put("notes", notes);
        values.put("photo_path", photoPath);
        values.put("favorite_food", favoriteFood);
        values.put("allergies", allergies);

        return db.insert(
                "pets",
                null,
                values
        );
    }

    public int updatePet(
            int id,
            String name,
            String breed,
            String type,
            String age,
            String gender,
            String weight,
            String notes,
            String photoPath,
            String favoriteFood,
            String allergies
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("name", name);
        values.put("breed", breed);
        values.put("type", type);
        values.put("age", age);
        values.put("gender", gender);
        values.put("weight", weight);
        values.put("notes", notes);
        values.put("photo_path", photoPath);
        values.put("favorite_food", favoriteFood);
        values.put("allergies", allergies);

        return db.update(
                "pets",
                values,
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public int deletePet(int id) {

        SQLiteDatabase db =
                getWritableDatabase();

        return db.delete(
                "pets",
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public List<Pet> getPets(int userId) {

        List<Pet> pets =
                new ArrayList<>();

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "pets",
                null,
                "user_id=?",
                new String[]{
                        String.valueOf(userId)
                },
                null,
                null,
                "id DESC"
        );

        while (cursor.moveToNext()) {

            pets.add(
                    createPetFromCursor(cursor)
            );
        }

        cursor.close();

        return pets;
    }

    public Pet getPetById(int id) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "pets",
                null,
                "id=?",
                new String[]{
                        String.valueOf(id)
                },
                null,
                null,
                null
        );

        Pet pet = null;

        if (cursor.moveToFirst()) {

            pet =
                    createPetFromCursor(cursor);
        }

        cursor.close();

        return pet;
    }

    private Pet createPetFromCursor(
            Cursor cursor
    ) {

        return new Pet(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),

                cursor.getInt(
                        cursor.getColumnIndexOrThrow("user_id")
                ),

                getStringOrEmpty(
                        cursor,
                        "name"
                ),

                getStringOrEmpty(
                        cursor,
                        "breed"
                ),

                getStringOrEmpty(
                        cursor,
                        "type"
                ),

                getStringOrEmpty(
                        cursor,
                        "age"
                ),

                getStringOrEmpty(
                        cursor,
                        "gender"
                ),

                getStringOrEmpty(
                        cursor,
                        "weight"
                ),

                getStringOrEmpty(
                        cursor,
                        "notes"
                ),

                getNullableString(
                        cursor,
                        "photo_path"
                ),

                getStringOrEmpty(
                        cursor,
                        "favorite_food"
                ),

                getStringOrEmpty(
                        cursor,
                        "allergies"
                )
        );
    }

    public int getPetCount(int userId) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT COUNT(*) FROM pets " +
                                "WHERE user_id=?",
                        new String[]{
                                String.valueOf(userId)
                        }
                );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // =========================================================
    // ROUTINES / TASKS
    // =========================================================

    public long addTask(
            int userId,
            String title,
            String description,
            String date,
            String time,
            String repeatType
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("user_id", userId);
        values.put("title", title);
        values.put("description", description);
        values.put("date", date);
        values.put("time", time);
        values.put("is_completed", 0);
        values.put(
                "repeat_type",
                repeatType == null
                        ? "none"
                        : repeatType
        );

        return db.insert(
                "tasks",
                null,
                values
        );
    }

    public long addTask(
            int userId,
            String title,
            String description,
            String date,
            String time
    ) {

        return addTask(
                userId,
                title,
                description,
                date,
                time,
                "none"
        );
    }

    public long addTask(Task task) {

        return addTask(
                task.getUserId(),
                task.getTitle(),
                task.getDescription(),
                task.getDate(),
                task.getTime(),
                task.getRepeatType()
        );
    }

    public int updateTask(
            int id,
            String title,
            String description,
            String date,
            String time,
            String repeatType
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("title", title);
        values.put("description", description);
        values.put("date", date);
        values.put("time", time);
        values.put(
                "repeat_type",
                repeatType == null
                        ? "none"
                        : repeatType
        );

        return db.update(
                "tasks",
                values,
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public int updateTask(
            int id,
            String title,
            String description,
            String date,
            String time
    ) {

        return updateTask(
                id,
                title,
                description,
                date,
                time,
                "none"
        );
    }

    public int updateTask(Task task) {

        return updateTask(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDate(),
                task.getTime(),
                task.getRepeatType()
        );
    }

    public int updateTaskDate(
            int id,
            String date
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("date", date);

        return db.update(
                "tasks",
                values,
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public int deleteTask(int id) {

        SQLiteDatabase db =
                getWritableDatabase();

        return db.delete(
                "tasks",
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public boolean deleteTask(
            int taskId,
            int userId
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        int result =
                db.delete(
                        "tasks",
                        "id=? AND user_id=?",
                        new String[]{
                                String.valueOf(taskId),
                                String.valueOf(userId)
                        }
                );

        return result > 0;
    }

    public int setTaskCompleted(
            int id,
            boolean completed
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                "is_completed",
                completed ? 1 : 0
        );

        return db.update(
                "tasks",
                values,
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public boolean setTaskDone(
            int taskId,
            int userId,
            boolean completed
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                "is_completed",
                completed ? 1 : 0
        );

        int result =
                db.update(
                        "tasks",
                        values,
                        "id=? AND user_id=?",
                        new String[]{
                                String.valueOf(taskId),
                                String.valueOf(userId)
                        }
                );

        return result > 0;
    }

    public List<Task> getTasks(int userId) {

        List<Task> tasks =
                new ArrayList<>();

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "tasks",
                null,
                "user_id=?",
                new String[]{
                        String.valueOf(userId)
                },
                null,
                null,
                "date ASC, time ASC"
        );

        while (cursor.moveToNext()) {

            tasks.add(
                    createTaskFromCursor(cursor)
            );
        }

        cursor.close();

        return tasks;
    }

    public Task getTaskById(int id) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "tasks",
                null,
                "id=?",
                new String[]{
                        String.valueOf(id)
                },
                null,
                null,
                null
        );

        Task task = null;

        if (cursor.moveToFirst()) {

            task =
                    createTaskFromCursor(cursor);
        }

        cursor.close();

        return task;
    }

    private Task createTaskFromCursor(
            Cursor cursor
    ) {

        Task task =
                new Task(
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        ),

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("user_id")
                        ),

                        getStringOrEmpty(
                                cursor,
                                "title"
                        ),

                        getStringOrEmpty(
                                cursor,
                                "description"
                        ),

                        getStringOrEmpty(
                                cursor,
                                "date"
                        ),

                        getStringOrEmpty(
                                cursor,
                                "time"
                        ),

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow(
                                        "is_completed"
                                )
                        ) == 1
                );

        int repeatIndex =
                cursor.getColumnIndex(
                        "repeat_type"
                );

        if (repeatIndex >= 0 &&
                !cursor.isNull(repeatIndex)) {

            task.setRepeatType(
                    cursor.getString(repeatIndex)
            );

        } else {

            task.setRepeatType("none");
        }

        return task;
    }

    public List<Task> getAllIncompleteTasks() {

        List<Task> result =
                new ArrayList<>();

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "tasks",
                null,
                "is_completed=0",
                null,
                null,
                null,
                "date ASC, time ASC"
        );

        while (cursor.moveToNext()) {

            result.add(
                    createTaskFromCursor(cursor)
            );
        }

        cursor.close();

        return result;
    }

    public int getTaskCount(int userId) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT COUNT(*) FROM tasks " +
                                "WHERE user_id=?",
                        new String[]{
                                String.valueOf(userId)
                        }
                );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    public int getCompletedTaskCount(
            int userId
    ) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT COUNT(*) FROM tasks " +
                                "WHERE user_id=? " +
                                "AND is_completed=1",
                        new String[]{
                                String.valueOf(userId)
                        }
                );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // =========================================================
    // EXPENSES
    // =========================================================

    public long addExpense(
            int userId,
            int petId,
            String title,
            double amount,
            String category,
            String date,
            String notes
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("user_id", userId);
        values.put("pet_id", petId);
        values.put("title", title);
        values.put("amount", amount);
        values.put("category", category);
        values.put("date", date);
        values.put("notes", notes);

        return db.insert(
                "expenses",
                null,
                values
        );
    }

    public int updateExpense(
            int id,
            int petId,
            String title,
            double amount,
            String category,
            String date,
            String notes
    ) {

        SQLiteDatabase db =
                getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put("pet_id", petId);
        values.put("title", title);
        values.put("amount", amount);
        values.put("category", category);
        values.put("date", date);
        values.put("notes", notes);

        return db.update(
                "expenses",
                values,
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public int deleteExpense(int id) {

        SQLiteDatabase db =
                getWritableDatabase();

        return db.delete(
                "expenses",
                "id=?",
                new String[]{
                        String.valueOf(id)
                }
        );
    }

    public List<Expense> getExpenses(
            int userId
    ) {

        List<Expense> list =
                new ArrayList<>();

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "expenses",
                null,
                "user_id=?",
                new String[]{
                        String.valueOf(userId)
                },
                null,
                null,
                "date DESC, id DESC"
        );

        while (cursor.moveToNext()) {

            list.add(
                    createExpenseFromCursor(cursor)
            );
        }

        cursor.close();

        return list;
    }

    public List<Expense> getExpensesByPet(
            int userId,
            int petId
    ) {

        List<Expense> list =
                new ArrayList<>();

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor = db.query(
                "expenses",
                null,
                "user_id=? AND pet_id=?",
                new String[]{
                        String.valueOf(userId),
                        String.valueOf(petId)
                },
                null,
                null,
                "date DESC, id DESC"
        );

        while (cursor.moveToNext()) {

            list.add(
                    createExpenseFromCursor(cursor)
            );
        }

        cursor.close();

        return list;
    }

    private Expense createExpenseFromCursor(
            Cursor cursor
    ) {

        int petId = -1;

        int petIndex =
                cursor.getColumnIndex("pet_id");

        if (petIndex >= 0 &&
                !cursor.isNull(petIndex)) {

            petId =
                    cursor.getInt(petIndex);
        }

        return new Expense(
                cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                ),

                cursor.getInt(
                        cursor.getColumnIndexOrThrow("user_id")
                ),

                petId,

                getStringOrEmpty(
                        cursor,
                        "title"
                ),

                cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount")
                ),

                getStringOrEmpty(
                        cursor,
                        "category"
                ),

                getStringOrEmpty(
                        cursor,
                        "date"
                ),

                getStringOrEmpty(
                        cursor,
                        "notes"
                )
        );
    }

    public double getTotalExpenses(
            int userId
    ) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT SUM(amount) " +
                                "FROM expenses " +
                                "WHERE user_id=?",
                        new String[]{
                                String.valueOf(userId)
                        }
                );

        double total = 0;

        if (cursor.moveToFirst() &&
                !cursor.isNull(0)) {

            total =
                    cursor.getDouble(0);
        }

        cursor.close();

        return total;
    }

    public double getMonthExpenses(
            int userId,
            String monthPrefix
    ) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT SUM(amount) " +
                                "FROM expenses " +
                                "WHERE user_id=? " +
                                "AND date LIKE ?",
                        new String[]{
                                String.valueOf(userId),
                                monthPrefix + "%"
                        }
                );

        double total = 0;

        if (cursor.moveToFirst() &&
                !cursor.isNull(0)) {

            total =
                    cursor.getDouble(0);
        }

        cursor.close();

        return total;
    }

    public double getTotalExpensesByPet(
            int userId,
            int petId
    ) {

        SQLiteDatabase db =
                getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT SUM(amount) " +
                                "FROM expenses " +
                                "WHERE user_id=? " +
                                "AND pet_id=?",
                        new String[]{
                                String.valueOf(userId),
                                String.valueOf(petId)
                        }
                );

        double total = 0;

        if (cursor.moveToFirst() &&
                !cursor.isNull(0)) {

            total =
                    cursor.getDouble(0);
        }

        cursor.close();

        return total;
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private String getStringOrEmpty(
            Cursor cursor,
            String column
    ) {

        int index =
                cursor.getColumnIndex(column);

        if (index < 0 ||
                cursor.isNull(index)) {

            return "";
        }

        return cursor.getString(index);
    }

    private String getNullableString(
            Cursor cursor,
            String column
    ) {

        int index =
                cursor.getColumnIndex(column);

        if (index < 0 ||
                cursor.isNull(index)) {

            return null;
        }

        return cursor.getString(index);
    }
}