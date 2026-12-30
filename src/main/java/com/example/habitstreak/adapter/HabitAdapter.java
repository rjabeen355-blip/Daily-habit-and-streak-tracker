package com.example.habitstreak.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.habitstreak.R;
import com.example.habitstreak.data.HabitDbHelper;
import com.example.habitstreak.model.Habit;

import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    public interface HabitActionListener {
        void onComplete(Habit habit);
        void onEdit(Habit habit);
        void onResetStreak(Habit habit);
        void onDelete(Habit habit);
    }

    private final Context context;
    private final List<Habit> habits;
    private final HabitActionListener listener;
    private int selectedPosition = -1;

    public HabitAdapter(Context context, List<Habit> habits, HabitActionListener listener) {
        this.context = context;
        this.habits = habits;
        this.listener = listener;
    }

    public Habit getSelectedHabit() {
        if (selectedPosition >= 0 && selectedPosition < habits.size()) {
            return habits.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habits.get(position);
        boolean completedToday = HabitDbHelper.getTodayDate().equals(habit.getLastCompletedDate());

        holder.tvTitle.setText(habit.getTitle());
        holder.tvMeta.setText(habit.getCategory() + " • Best: " + habit.getBestStreak() + " days");
        holder.tvStreak.setText(habit.getCurrentStreak() + " day streak");

        if (completedToday) {
            holder.btnCheckIn.setText("Done Today");
            holder.btnCheckIn.setTextColor(ContextCompat.getColor(context, R.color.completedGreen));
        } else {
            holder.btnCheckIn.setText("Check In");
            holder.btnCheckIn.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary));
        }

        holder.btnCheckIn.setOnClickListener(v -> listener.onComplete(habit));

        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.btnMore);
            popup.inflate(R.menu.menu_habit_popup);
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.pop_complete) listener.onComplete(habit);
                else if (id == R.id.pop_edit) listener.onEdit(habit);
                else if (id == R.id.pop_reset) listener.onResetStreak(habit);
                else if (id == R.id.pop_delete) listener.onDelete(habit);
                return true;
            });
            popup.show();
        });

        holder.itemView.setOnLongClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            return false;
        });
    }

    @Override
    public int getItemCount() { return habits.size(); }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMeta, tvStreak;
        Button btnCheckIn;
        ImageButton btnMore;

        HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvHabitTitle);
            tvMeta = itemView.findViewById(R.id.tvHabitMeta);
            tvStreak = itemView.findViewById(R.id.tvStreakBadge);
            btnCheckIn = itemView.findViewById(R.id.btnQuickComplete);
            btnMore = itemView.findViewById(R.id.btnHabitMore);
        }
    }
}