package com.example.habitstreak.activity;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitContentProvider;
import com.example.habitstreak.data.HabitDbHelper;
import com.example.habitstreak.data.SessionManager;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SessionManager session = new SessionManager(this);
        ((TextView) findViewById(R.id.tvProfileName)).setText(session.getUserName());
        ((TextView) findViewById(R.id.tvProfileEmail)).setText(session.getUserEmail());

        int count = 0;
        int topStreak = 0;
        Cursor cursor = getContentResolver().query(
                HabitContentProvider.CONTENT_URI,
                null,
                HabitDbHelper.COL_HABIT_USER + "=?",
                new String[]{session.getUserEmail().toLowerCase(Locale.ROOT)},
                null);
        if (cursor != null) {
            count = cursor.getCount();
            while (cursor.moveToNext()) {
                int best = cursor.getInt(cursor.getColumnIndexOrThrow(HabitDbHelper.COL_BEST_STREAK));
                if (best > topStreak) topStreak = best;
            }
            cursor.close();
        }

        ((TextView) findViewById(R.id.tvProfileStats)).setText(
                "Active Habits: " + count + "\nTop Streak Achieved: " + topStreak + " days");

        findViewById(R.id.btnProfileLogout).setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}