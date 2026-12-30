package com.example.habitstreak.model;

public class Habit {
    private long id;
    private String userEmail;
    private String title;
    private String category;
    private String notes;
    private int currentStreak;
    private int bestStreak;
    private String lastCompletedDate;

    public Habit() {}

    public Habit(long id, String userEmail, String title, String category, String notes,
                 int currentStreak, int bestStreak, String lastCompletedDate) {
        this.id = id;
        this.userEmail = userEmail;
        this.title = title;
        this.category = category;
        this.notes = notes;
        this.currentStreak = currentStreak;
        this.bestStreak = bestStreak;
        this.lastCompletedDate = lastCompletedDate;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }
    public String getLastCompletedDate() { return lastCompletedDate; }
    public void setLastCompletedDate(String lastCompletedDate) { this.lastCompletedDate = lastCompletedDate; }
}