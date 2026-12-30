package com.example.habitstreak.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.habitstreak.fragment.HabitsFragment;
import com.example.habitstreak.fragment.InsightsFragment;
import com.example.habitstreak.fragment.ModulesFragment;

public class DashboardPagerAdapter extends FragmentStateAdapter {
    public DashboardPagerAdapter(@NonNull FragmentActivity fa) { super(fa); }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 1) return new HabitsFragment();
        if (position == 2) return new InsightsFragment();
        return new ModulesFragment();
    }

    @Override
    public int getItemCount() { return 3; }
}