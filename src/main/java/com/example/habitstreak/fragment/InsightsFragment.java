package com.example.habitstreak.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitDbHelper;
import com.example.habitstreak.data.SessionManager;
import com.example.habitstreak.model.Habit;
import com.example.habitstreak.network.QuoteApiClient;
import com.example.habitstreak.util.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class InsightsFragment extends Fragment {
    private TextView tvStats, tvLastSync, tvQuote, tvAuthor;
    private SessionManager session;
    private HabitDbHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_insights, container, false);
        session = new SessionManager(requireContext());
        dbHelper = new HabitDbHelper(requireContext());

        tvStats = v.findViewById(R.id.tvStatsSummary);
        tvLastSync = v.findViewById(R.id.tvLastSync);
        tvQuote = v.findViewById(R.id.tvApiQuote);
        tvAuthor = v.findViewById(R.id.tvApiAuthor);

        v.findViewById(R.id.btnFetchQuote).setOnClickListener(view -> fetchQuote());
        v.findViewById(R.id.btnTriggerReminder).setOnClickListener(view -> {
            NotificationHelper.sendNotification(requireContext(),
                    "Daily Habit Check-In", "Don't break the chain today!");
            Toast.makeText(requireContext(), "Notification sent", Toast.LENGTH_SHORT).show();
        });

        loadCachedQuote();
        refreshStats();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    private void refreshStats() {
        List<Habit> list = dbHelper.getHabitsForUser(session.getUserEmail(), "All");
        int completed = 0;
        int best = 0;
        String today = HabitDbHelper.getTodayDate();
        for (Habit h : list) {
            if (today.equals(h.getLastCompletedDate())) completed++;
            if (h.getBestStreak() > best) best = h.getBestStreak();
        }
        tvStats.setText("Total Habits: " + list.size() +
                "\nCompleted Today: " + completed +
                "\nBest Streak: " + best + " days");
        tvLastSync.setText("Last Sync: " + session.getLastSync());
    }

    private void loadCachedQuote() {
        String q = session.getCachedQuote();
        if (!q.isEmpty()) {
            tvQuote.setText("\"" + q + "\"");
            tvAuthor.setText("- " + session.getCachedAuthor());
        }
    }

    public void fetchQuote() {
        tvQuote.setText("Fetching from REST API...");
        QuoteApiClient.fetchRandomQuote(new QuoteApiClient.QuoteCallback() {
            @Override
            public void onSuccess(String quote, String author) {
                String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
                session.saveQuoteCache(quote, author, time);
                tvQuote.setText("\"" + quote + "\"");
                tvAuthor.setText("- " + author);
                tvLastSync.setText("Last Sync: " + time + " (Online)");
            }

            @Override
            public void onError(String message) {
                loadCachedQuote();
                Toast.makeText(requireContext(), "Offline mode: using cached quote", Toast.LENGTH_SHORT).show();
            }
        });
    }
}