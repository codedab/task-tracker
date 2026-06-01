package com.app.tasktracker.database.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;
    private String description;
    private boolean completed;
    private long dueDateMillis;   // 0 = no due date
    private long reminderMillis;  // 0 = no reminder
    private long createdAtMillis;
    private long completedAtMillis; // 0 = not completed

    public Task() {
        this.createdAtMillis = System.currentTimeMillis();
    }

    public Task(String title, String description, long dueDateMillis, long reminderMillis) {
        this.title = title;
        this.description = description;
        this.dueDateMillis = dueDateMillis;
        this.reminderMillis = reminderMillis;
        this.completed = false;
        this.createdAtMillis = System.currentTimeMillis();
    }

    // Getters
    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public long getDueDateMillis() { return dueDateMillis; }
    public long getReminderMillis() { return reminderMillis; }
    public long getCreatedAtMillis() { return createdAtMillis; }
    public long getCompletedAtMillis() { return completedAtMillis; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCompleted(boolean completed) {
        this.completed = completed;
        this.completedAtMillis = completed ? System.currentTimeMillis() : 0;
    }
    public void setDueDateMillis(long dueDateMillis) { this.dueDateMillis = dueDateMillis; }
    public void setReminderMillis(long reminderMillis) { this.reminderMillis = reminderMillis; }
    public void setCreatedAtMillis(long createdAtMillis) { this.createdAtMillis = createdAtMillis; }
    public void setCompletedAtMillis(long completedAtMillis) { this.completedAtMillis = completedAtMillis; }
}
