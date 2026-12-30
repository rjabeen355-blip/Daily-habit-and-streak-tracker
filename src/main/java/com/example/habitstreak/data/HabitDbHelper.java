package com.example.habitstreak.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.habitstreak.model.Habit;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HabitDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "habitstreak.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";

    public static final String TABLE_HABITS = "habits";
    public static final String COL_ID = "_id";
    public static final String COL_HABIT_USER = "user_email";
    public static final String COL_TITLE = "title";
    public static final String COL_CATEGORY = "category";
    public static final String COL_NOTES = "notes";
    public static final String COL_STREAK = "current_streak";
    public static final String COL_BEST_STREAK = "best_streak";
    public static final String COL_LAST_DATE = "last_completed_date";

    public HabitDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT NOT NULL, " +
                COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_HABITS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HABIT_USER + " TEXT NOT NULL, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_CATEGORY + " TEXT NOT NULL, " +
                COL_NOTES + " TEXT, " +
                COL_STREAK + " INTEGER DEFAULT 0, " +
                COL_BEST_STREAK + " INTEGER DEFAULT 0, " +
                COL_LAST_DATE + " TEXT DEFAULT '')");

        ContentValues demo = new ContentValues();
        demo.put(COL_USER_NAME, "Alex Rivera");
        demo.put(COL_USER_EMAIL, "demo@habit.com");
        demo.put(COL_USER_PASSWORD, "123456");
        db.insert(TABLE_USERS, null, demo);
        seedDefaultHabits(db, "demo@habit.com");
    }

    private void seedDefaultHabits(SQLiteDatabase db, String email) {
        String[][] defaults = {
                {"Drink 2L Water", "Health", "Hydrate early morning"},
                {"Read 15 Pages", "Learning", "Non-fiction or tech"},
                {"20 Min Walk", "Fitness", "Evening outdoor walk"}
        };
        for (String[] item : defaults) {
            ContentValues cv = new ContentValues();
            cv.put(COL_HABIT_USER, email);
            cv.put(COL_TITLE, item[0]);
            cv.put(COL_CATEGORY, item[1]);
            cv.put(COL_NOTES, item[2]);
            cv.put(COL_STREAK, 2);
            cv.put(COL_BEST_STREAK, 5);
            cv.put(COL_LAST_DATE, getYesterdayDate());
            db.insert(TABLE_HABITS, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITS);
        onCreate(db);
    }

    public boolean registerUser(String name, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, name);
        cv.put(COL_USER_EMAIL, email.toLowerCase(Locale.ROOT));
        cv.put(COL_USER_PASSWORD, password);
        long res = db.insert(TABLE_USERS, null, cv);
        if (res != -1) {
            seedDefaultHabits(db, email.toLowerCase(Locale.ROOT));
            return true;
        }
        return false;
    }

    public String authenticateUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_NAME},
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email.toLowerCase(Locale.ROOT), password}, null, null, null);
        String name = null;
        if (c.moveToFirst()) name = c.getString(0);
        c.close();
        return name;
    }

    public boolean userExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=?", new String[]{email.toLowerCase(Locale.ROOT)},
                null, null, null);
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newPassword);
        int rows = db.update(TABLE_USERS, cv, COL_USER_EMAIL + "=?",
                new String[]{email.toLowerCase(Locale.ROOT)});
        return rows > 0;
    }

    public List<Habit> getHabitsForUser(String email, String categoryFilter) {
        List<Habit> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = COL_HABIT_USER + "=?";
        List<String> args = new ArrayList<>();
        args.add(email.toLowerCase(Locale.ROOT));

        if (categoryFilter != null && !categoryFilter.equals("All")) {
            selection += " AND " + COL_CATEGORY + "=?";
            args.add(categoryFilter);
        }

        Cursor c = db.query(TABLE_HABITS, null, selection,
                args.toArray(new String[0]), null, null, COL_ID + " DESC");
        while (c.moveToNext()) {
            list.add(new Habit(
                    c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_HABIT_USER)),
                    c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                    c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                    c.getString(c.getColumnIndexOrThrow(COL_NOTES)),
                    c.getInt(c.getColumnIndexOrThrow(COL_STREAK)),
                    c.getInt(c.getColumnIndexOrThrow(COL_BEST_STREAK)),
                    c.getString(c.getColumnIndexOrThrow(COL_LAST_DATE))
            ));
        }
        c.close();
        return list;
    }

    public Habit getHabitById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_HABITS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Habit h = null;
        if (c.moveToFirst()) {
            h = new Habit(
                    c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_HABIT_USER)),
                    c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                    c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                    c.getString(c.getColumnIndexOrThrow(COL_NOTES)),
                    c.getInt(c.getColumnIndexOrThrow(COL_STREAK)),
                    c.getInt(c.getColumnIndexOrThrow(COL_BEST_STREAK)),
                    c.getString(c.getColumnIndexOrThrow(COL_LAST_DATE))
            );
        }
        c.close();
        return h;
    }

    public static String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().getTime());
    }

    public static String getYesterdayDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -1);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }
}