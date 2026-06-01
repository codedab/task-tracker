package com.app.tasktracker.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.app.tasktracker.database.AppDatabase;
import com.app.tasktracker.database.dao.TaskDao;
import com.app.tasktracker.database.entity.Task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {

    private final TaskDao taskDao;
    private final ExecutorService executor;

    public TaskRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        taskDao = db.taskDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Task>> getAllTasks() {
        return taskDao.getAllTasks();
    }

    public LiveData<List<Task>> getPendingTasks() {
        return taskDao.getPendingTasks();
    }

    public LiveData<List<Task>> getCompletedTasks() {
        return taskDao.getCompletedTasks();
    }

    public LiveData<Integer> getTotalCount() {
        return taskDao.getTotalCount();
    }

    public LiveData<Integer> getCompletedCount() {
        return taskDao.getCompletedCount();
    }

    public void insert(Task task, InsertCallback callback) {
        executor.execute(() -> {
            long id = taskDao.insert(task);
            if (callback != null) callback.onInserted(id);
        });
    }

    public void update(Task task) {
        executor.execute(() -> taskDao.update(task));
    }

    public void delete(Task task) {
        executor.execute(() -> taskDao.delete(task));
    }

    public void deleteById(long id) {
        executor.execute(() -> taskDao.deleteById(id));
    }

    public void getTaskById(long id, TaskCallback callback) {
        executor.execute(() -> {
            Task task = taskDao.getTaskById(id);
            if (callback != null) callback.onLoaded(task);
        });
    }

    public void getTasksWithReminders(RemindersCallback callback) {
        executor.execute(() -> {
            List<Task> tasks = taskDao.getTasksWithReminders();
            if (callback != null) callback.onLoaded(tasks);
        });
    }

    public interface InsertCallback {
        void onInserted(long id);
    }

    public interface TaskCallback {
        void onLoaded(Task task);
    }

    public interface RemindersCallback {
        void onLoaded(List<Task> tasks);
    }
}
