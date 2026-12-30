package com.example.habitstreak.data;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "HabitStreakPrefs";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_CACHED_QUOTE = "cached_quote";
    private static final String KEY_CACHED_AUTHOR = "cached_author";
    private static final String KEY_LAST_SYNC = "last_sync";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void createLoginSession(String name, String email) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public boolean isLoggedIn() { return prefs.getBoolean(KEY_LOGGED_IN, false); }
    public String getUserName() { return prefs.getString(KEY_NAME, "Habit User"); }
    public String getUserEmail() { return prefs.getString(KEY_EMAIL, ""); }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .remove(KEY_NAME)
                .remove(KEY_EMAIL)
                .apply();
    }

    public boolean isDarkMode() { return prefs.getBoolean(KEY_DARK_MODE, false); }
    public void setDarkMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public void saveQuoteCache(String quote, String author, String syncTime) {
        prefs.edit()
                .putString(KEY_CACHED_QUOTE, quote)
                .putString(KEY_CACHED_AUTHOR, author)
                .putString(KEY_LAST_SYNC, syncTime)
                .apply();
    }

    public String getCachedQuote() { return prefs.getString(KEY_CACHED_QUOTE, ""); }
    public String getCachedAuthor() { return prefs.getString(KEY_CACHED_AUTHOR, ""); }
    public String getLastSync() { return prefs.getString(KEY_LAST_SYNC, "Never"); }
}