package com.example.habitstreak.data;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class HabitContentProvider extends ContentProvider {
    public static final String AUTHORITY = "com.example.habitstreak.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/habits");

    private static final int HABITS = 1;
    private static final int HABIT_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        uriMatcher.addURI(AUTHORITY, "habits", HABITS);
        uriMatcher.addURI(AUTHORITY, "habits/#", HABIT_ID);
    }

    private HabitDbHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new HabitDbHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        if (uriMatcher.match(uri) == HABITS) {
            cursor = db.query(HabitDbHelper.TABLE_HABITS, projection, selection, selectionArgs, null, null, sortOrder);
        } else if (uriMatcher.match(uri) == HABIT_ID) {
            cursor = db.query(HabitDbHelper.TABLE_HABITS, projection,
                    HabitDbHelper.COL_ID + "=?", new String[]{uri.getLastPathSegment()}, null, null, sortOrder);
        } else {
            throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        if (getContext() != null) cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".habits";
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(HabitDbHelper.TABLE_HABITS, null, values);
        if (id > 0 && getContext() != null) {
            Uri inserted = ContentUris.withAppendedId(CONTENT_URI, id);
            getContext().getContentResolver().notifyChange(inserted, null);
            return inserted;
        }
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count;
        if (uriMatcher.match(uri) == HABIT_ID) {
            count = db.delete(HabitDbHelper.TABLE_HABITS,
                    HabitDbHelper.COL_ID + "=?", new String[]{uri.getLastPathSegment()});
        } else {
            count = db.delete(HabitDbHelper.TABLE_HABITS, selection, selectionArgs);
        }
        if (count > 0 && getContext() != null) getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count;
        if (uriMatcher.match(uri) == HABIT_ID) {
            count = db.update(HabitDbHelper.TABLE_HABITS, values,
                    HabitDbHelper.COL_ID + "=?", new String[]{uri.getLastPathSegment()});
        } else {
            count = db.update(HabitDbHelper.TABLE_HABITS, values, selection, selectionArgs);
        }
        if (count > 0 && getContext() != null) getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }
}