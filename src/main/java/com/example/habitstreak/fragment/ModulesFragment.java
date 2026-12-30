package com.example.habitstreak.fragment;

import android.content.Intent;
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
import com.example.habitstreak.activity.AddEditHabitActivity;
import com.example.habitstreak.activity.DashboardActivity;
import com.example.habitstreak.activity.ProfileActivity;
import com.example.habitstreak.activity.WebViewActivity;
import com.example.habitstreak.data.SessionManager;
import com.example.habitstreak.util.NotificationHelper;

public class ModulesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_modules, container, false);
        SessionManager session = new SessionManager(requireContext());

        TextView tvWelcome = v.findViewById(R.id.tvWelcomeBanner);
        tvWelcome.setText("Hello, " + session.getUserName() + "!");

        v.findViewById(R.id.cardTodayHabits).setOnClickListener(view -> {
            if (getActivity() instanceof DashboardActivity) ((DashboardActivity) getActivity()).switchToTab(1);
        });
        v.findViewById(R.id.cardAddHabit).setOnClickListener(view ->
                startActivity(new Intent(requireContext(), AddEditHabitActivity.class)));
        v.findViewById(R.id.cardInsights).setOnClickListener(view -> {
            if (getActivity() instanceof DashboardActivity) ((DashboardActivity) getActivity()).switchToTab(2);
        });
        v.findViewById(R.id.cardWebView).setOnClickListener(view ->
                startActivity(new Intent(requireContext(), WebViewActivity.class)));
        v.findViewById(R.id.cardProfile).setOnClickListener(view ->
                startActivity(new Intent(requireContext(), ProfileActivity.class)));
        v.findViewById(R.id.cardNotify).setOnClickListener(view -> {
            NotificationHelper.sendNotification(requireContext(),
                    "HabitStreak Reminder", "Keep your streak alive-check in on today's habits!");
            Toast.makeText(requireContext(), "Reminder notification sent!", Toast.LENGTH_SHORT).show();
        });

        return v;
    }
}