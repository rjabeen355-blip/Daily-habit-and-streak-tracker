package com.example.habitstreak.fragment;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habitstreak.R;
import com.example.habitstreak.activity.AddEditHabitActivity;
import com.example.habitstreak.adapter.HabitAdapter;
import com.example.habitstreak.data.HabitContentProvider;
import com.example.habitstreak.data.HabitDbHelper;
import com.example.habitstreak.data.SessionManager;
import com.example.habitstreak.model.Habit;
import com.example.habitstreak.util.NotificationHelper;

import java.util.ArrayList;
import java.util.List;

public class HabitsFragment extends Fragment implements HabitAdapter.HabitActionListener {
    private HabitDbHelper dbHelper;
    private SessionManager session;
    private HabitAdapter adapter;
    private final List<Habit> habitList = new ArrayList<>();
    private TextView tvEmpty;
    private String selectedCategory = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_habits, container, false);
        dbHelper = new HabitDbHelper(requireContext());
        session = new SessionManager(requireContext());

        tvEmpty = v.findViewById(R.id.tvEmptyHabits);
        RecyclerView recyclerView = v.findViewById(R.id.recyclerHabits);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HabitAdapter(requireContext(), habitList, this);
        recyclerView.setAdapter(adapter);
        registerForContextMenu(recyclerView);

        Spinner spinner = v.findViewById(R.id.spinnerFilterCategory);
        String[] categories = {"All", "Health", "Fitness", "Learning", "Mindfulness", "Productivity"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinner.setAdapter(spinnerAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                selectedCategory = categories[pos];
                loadHabits();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        loadHabits();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHabits();
    }

    private void loadHabits() {
        habitList.clear();
        habitList.addAll(dbHelper.getHabitsForUser(session.getUserEmail(), selectedCategory));
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(habitList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_habit_context, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        Habit selected = adapter.getSelectedHabit();
        if (selected == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_complete) { onComplete(selected); return true; }
        if (id == R.id.ctx_edit) { onEdit(selected); return true; }
        if (id == R.id.ctx_delete) { onDelete(selected); return true; }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onComplete(Habit habit) {
        String today = HabitDbHelper.getTodayDate();
        if (today.equals(habit.getLastCompletedDate())) {
            Toast.makeText(requireContext(), "Already completed today!", Toast.LENGTH_SHORT).show();
            return;
        }
        int newStreak = HabitDbHelper.getYesterdayDate().equals(habit.getLastCompletedDate())
                ? habit.getCurrentStreak() + 1 : 1;
        int bestStreak = Math.max(habit.getBestStreak(), newStreak);

        ContentValues cv = new ContentValues();
        cv.put(HabitDbHelper.COL_STREAK, newStreak);
        cv.put(HabitDbHelper.COL_BEST_STREAK, bestStreak);
        cv.put(HabitDbHelper.COL_LAST_DATE, today);

        Uri uri = ContentUris.withAppendedId(HabitContentProvider.CONTENT_URI, habit.getId());
        requireContext().getContentResolver().update(uri, cv, null, null);

        NotificationHelper.sendNotification(requireContext(),
                "Streak Updated!", habit.getTitle() + " is now at " + newStreak + " day(s)!");
        loadHabits();
    }

    @Override
    public void onEdit(Habit habit) {
        Intent intent = new Intent(requireContext(), AddEditHabitActivity.class);
        intent.putExtra("habit_id", habit.getId());
        startActivity(intent);
    }

    @Override
    public void onResetStreak(Habit habit) {
        ContentValues cv = new ContentValues();
        cv.put(HabitDbHelper.COL_STREAK, 0);
        cv.put(HabitDbHelper.COL_LAST_DATE, "");
        Uri uri = ContentUris.withAppendedId(HabitContentProvider.CONTENT_URI, habit.getId());
        requireContext().getContentResolver().update(uri, cv, null, null);
        Toast.makeText(requireContext(), "Streak reset.", Toast.LENGTH_SHORT).show();
        loadHabits();
    }

    @Override
    public void onDelete(Habit habit) {
        Uri uri = ContentUris.withAppendedId(HabitContentProvider.CONTENT_URI, habit.getId());
        requireContext().getContentResolver().delete(uri, null, null);
        Toast.makeText(requireContext(), "Habit deleted.", Toast.LENGTH_SHORT).show();
        loadHabits();
    }
}