package com.app.tasktracker.ui.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.app.tasktracker.R;
import com.app.tasktracker.database.entity.Task;
import com.app.tasktracker.notification.NotificationHelper;
import com.app.tasktracker.viewmodel.TaskViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";
    private static final long NO_TASK = -1;

    private TaskViewModel viewModel;
    private EditText editTitle, editDescription;
    private TextView textDueDate, textReminderTime;
    private long dueDateMillis = 0;
    private long reminderMillis = 0;
    private long editingTaskId = NO_TASK;
    private Task editingTask = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        editTitle = findViewById(R.id.edit_task_title);
        editDescription = findViewById(R.id.edit_task_description);
        textDueDate = findViewById(R.id.text_selected_due_date);
        textReminderTime = findViewById(R.id.text_selected_reminder);

        Button btnPickDate = findViewById(R.id.btn_pick_date);
        Button btnPickReminder = findViewById(R.id.btn_pick_reminder);
        Button btnSave = findViewById(R.id.btn_save_task);

        editingTaskId = getIntent().getLongExtra(EXTRA_TASK_ID, NO_TASK);

        if (editingTaskId != NO_TASK) {
            setTitle("Edit Task");
            viewModel.getTaskById(editingTaskId, task -> runOnUiThread(() -> {
                if (task != null) {
                    editingTask = task;
                    editTitle.setText(task.getTitle());
                    editDescription.setText(task.getDescription());
                    dueDateMillis = task.getDueDateMillis();
                    reminderMillis = task.getReminderMillis();
                    updateDateDisplay();
                    updateReminderDisplay();
                }
            }));
        } else {
            setTitle("New Task");
        }

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickReminder.setOnClickListener(v -> showReminderPicker());
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            cal.set(year, month, day, 23, 59, 0);
            dueDateMillis = cal.getTimeInMillis();
            updateDateDisplay();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showReminderPicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            new TimePickerDialog(this, (tp, hour, minute) -> {
                cal.set(year, month, day, hour, minute, 0);
                reminderMillis = cal.getTimeInMillis();
                updateReminderDisplay();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateDisplay() {
        if (dueDateMillis > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            textDueDate.setText(sdf.format(new Date(dueDateMillis)));
        }
    }

    private void updateReminderDisplay() {
        if (reminderMillis > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            textReminderTime.setText(sdf.format(new Date(reminderMillis)));
        }
    }

    private void saveTask() {
        String title = editTitle.getText().toString().trim();
        if (title.isEmpty()) {
            editTitle.setError("Title is required");
            return;
        }

        String description = editDescription.getText().toString().trim();

        if (editingTaskId != NO_TASK && editingTask != null) {
            editingTask.setTitle(title);
            editingTask.setDescription(description);
            editingTask.setDueDateMillis(dueDateMillis);
            editingTask.setReminderMillis(reminderMillis);
            viewModel.updateTask(editingTask);
            if (reminderMillis > 0) NotificationHelper.scheduleReminder(this, editingTask);
        } else {
            Task task = new Task(title, description, dueDateMillis, reminderMillis);
            viewModel.insertTask(task, id -> runOnUiThread(() -> {
                task.setId(id);
                if (reminderMillis > 0) NotificationHelper.scheduleReminder(this, task);
            }));
        }

        Toast.makeText(this, "Task saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
