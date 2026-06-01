package com.app.tasktracker.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.app.tasktracker.database.entity.Task;
import com.app.tasktracker.repository.TaskRepository;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;
    private final LiveData<List<Task>> allTasks;
    private final LiveData<List<Task>> pendingTasks;
    private final LiveData<List<Task>> completedTasks;
    private final LiveData<Integer> totalCount;
    private final LiveData<Integer> completedCount;

    public TaskViewModel(Application application) {
        super(application);
        repository = new TaskRepository(application);
        allTasks = repository.getAllTasks();
        pendingTasks = repository.getPendingTasks();
        completedTasks = repository.getCompletedTasks();
        totalCount = repository.getTotalCount();
        completedCount = repository.getCompletedCount();
    }

    public LiveData<List<Task>> getAllTasks() { return allTasks; }
    public LiveData<List<Task>> getPendingTasks() { return pendingTasks; }
    public LiveData<List<Task>> getCompletedTasks() { return completedTasks; }
    public LiveData<Integer> getTotalCount() { return totalCount; }
    public LiveData<Integer> getCompletedCount() { return completedCount; }

    public void insertTask(Task task, TaskRepository.InsertCallback callback) {
        repository.insert(task, callback);
    }

    public void updateTask(Task task) {
        repository.update(task);
    }

    public void deleteTask(Task task) {
        repository.delete(task);
    }

    public void deleteTaskById(long id) {
        repository.deleteById(id);
    }

    public void getTaskById(long id, TaskRepository.TaskCallback callback) {
        repository.getTaskById(id, callback);
    }

    public void toggleComplete(Task task) {
        task.setCompleted(!task.isCompleted());
        repository.update(task);
    }
}
