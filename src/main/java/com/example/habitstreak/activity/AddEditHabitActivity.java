package com.example.habitstreak.activity;

import android.content.ContentUris;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitContentProvider;
import com.example.habitstreak.data.HabitDbHelper;
import com.example.habitstreak.data.SessionManager;
import com.example.habitstreak.model.Habit;

public class AddEditHabitActivity extends AppCompatActivity {
    private long editHabitId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_habit);

        EditText etTitle = findViewById(R.id.etHabitTitle);
        EditText etNotes = findViewById(R.id.etHabitNotes);
        Spinner spinner = findViewById(R.id.spinnerCategory);
        TextView tvHeader = findViewById(R.id.tvAddEditHeader);

        String[] categories = {"Health", "Fitness", "Learning", "Mindfulness", "Productivity"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinner.setAdapter(adapter);

        editHabitId = getIntent().getLongExtra("habit_id", -1);
        HabitDbHelper dbHelper = new HabitDbHelper(this);

        if (editHabitId != -1) {
            tvHeader.setText("Edit Habit");
            Habit h = dbHelper.getHabitById(editHabitId);
            if (h != null) {
                etTitle.setText(h.getTitle());
                etNotes.setText(h.getNotes());
                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(h.getCategory())) spinner.setSelection(i);
                }
            }
        }

        SessionManager session = new SessionManager(this);
        findViewById(R.id.btnSaveHabit).setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();
            String cat = spinner.getSelectedItem().toString();

            if (title.isEmpty()) {
                etTitle.setError("Habit title is required");
                return;
            }

            ContentValues cv = new ContentValues();
            cv.put(HabitDbHelper.COL_HABIT_USER, session.getUserEmail());
            cv.put(HabitDbHelper.COL_TITLE, title);
            cv.put(HabitDbHelper.COL_CATEGORY, cat);
            cv.put(HabitDbHelper.COL_NOTES, notes);

            if (editHabitId == -1) {
                cv.put(HabitDbHelper.COL_STREAK, 0);
                cv.put(HabitDbHelper.COL_BEST_STREAK, 0);
                cv.put(HabitDbHelper.COL_LAST_DATE, "");
                getContentResolver().insert(HabitContentProvider.CONTENT_URI, cv);
                Toast.makeText(this, "Habit created!", Toast.LENGTH_SHORT).show();
            } else {
                Uri uri = ContentUris.withAppendedId(HabitContentProvider.CONTENT_URI, editHabitId);
                getContentResolver().update(uri, cv, null, null);
                Toast.makeText(this, "Habit updated!", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }
}