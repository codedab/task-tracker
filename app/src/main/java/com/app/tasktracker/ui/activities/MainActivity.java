package com.app.tasktracker.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.tasktracker.R;
import com.app.tasktracker.database.entity.Task;
import com.app.tasktracker.notification.NotificationHelper;
import com.app.tasktracker.ui.adapters.TaskAdapter;
import com.app.tasktracker.viewmodel.TaskViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskInteractionListener {

    private TaskViewModel viewModel;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setSupportActionBar(findViewById(R.id.toolbar));

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.recycler_tasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TaskAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel.getAllTasks().observe(this, tasks -> adapter.submitList(tasks));

        FloatingActionButton fab = findViewById(R.id.fab_add_task);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_statistics) {
            startActivity(new Intent(this, StatisticsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onTaskChecked(Task task) {
        viewModel.toggleComplete(task);
        String msg = task.isCompleted() ? "Task marked incomplete" : "Task completed!";
        Snackbar.make(findViewById(R.id.recycler_tasks), msg, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onTaskClicked(Task task) {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        intent.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.getId());
        startActivity(intent);
    }

    @Override
    public void onTaskDeleted(Task task) {
        NotificationHelper.cancelReminder(this, task.getId());
        viewModel.deleteTask(task);
        Snackbar.make(findViewById(R.id.recycler_tasks), "Task deleted", Snackbar.LENGTH_SHORT).show();
    }
}
