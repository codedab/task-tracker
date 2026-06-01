package com.app.tasktracker.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.tasktracker.database.entity.Task;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM tasks ORDER BY createdAtMillis DESC")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM tasks WHERE completed = 0 ORDER BY dueDateMillis ASC")
    LiveData<List<Task>> getPendingTasks();

    @Query("SELECT * FROM tasks WHERE completed = 1 ORDER BY completedAtMillis DESC")
    LiveData<List<Task>> getCompletedTasks();

    @Query("SELECT * FROM tasks WHERE id = :id")
    Task getTaskById(long id);

    @Query("SELECT COUNT(*) FROM tasks")
    LiveData<Integer> getTotalCount();

    @Query("SELECT COUNT(*) FROM tasks WHERE completed = 1")
    LiveData<Integer> getCompletedCount();

    @Query("SELECT * FROM tasks WHERE reminderMillis > 0 AND completed = 0")
    List<Task> getTasksWithReminders();

    @Query("DELETE FROM tasks WHERE id = :id")
    void deleteById(long id);
}
