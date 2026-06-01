package com.app.tasktracker;

import com.app.tasktracker.database.entity.Task;

import org.junit.Test;

import static org.junit.Assert.*;

public class TaskUnitTest {

    @Test
    public void task_creation_defaults_to_incomplete() {
        Task task = new Task("Buy groceries", "Milk, eggs", 0, 0);
        assertFalse(task.isCompleted());
    }

    @Test
    public void task_toggle_complete_sets_completed_true() {
        Task task = new Task("Write report", "Quarterly report", 0, 0);
        task.setCompleted(true);
        assertTrue(task.isCompleted());
    }

    @Test
    public void task_toggle_complete_records_timestamp() {
        Task task = new Task("Exercise", "Morning run", 0, 0);
        long before = System.currentTimeMillis();
        task.setCompleted(true);
        long after = System.currentTimeMillis();
        assertTrue(task.getCompletedAtMillis() >= before);
        assertTrue(task.getCompletedAtMillis() <= after);
    }

    @Test
    public void task_incomplete_resets_completed_timestamp() {
        Task task = new Task("Read book", "Chapter 5", 0, 0);
        task.setCompleted(true);
        task.setCompleted(false);
        assertEquals(0, task.getCompletedAtMillis());
    }

    @Test
    public void task_title_is_set_correctly() {
        String title = "Submit assignment";
        Task task = new Task(title, "", 0, 0);
        assertEquals(title, task.getTitle());
    }

    @Test
    public void task_due_date_is_stored() {
        long dueDate = System.currentTimeMillis() + 86400000L;
        Task task = new Task("Deadline task", "", dueDate, 0);
        assertEquals(dueDate, task.getDueDateMillis());
    }

    @Test
    public void task_reminder_is_stored() {
        long reminder = System.currentTimeMillis() + 3600000L;
        Task task = new Task("Reminder task", "", 0, reminder);
        assertEquals(reminder, task.getReminderMillis());
    }
}
