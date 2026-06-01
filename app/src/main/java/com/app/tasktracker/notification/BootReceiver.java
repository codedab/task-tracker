package com.app.tasktracker.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.app.tasktracker.database.AppDatabase;
import com.app.tasktracker.database.entity.Task;

import java.util.List;
import java.util.concurrent.Executors;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        Executors.newSingleThreadExecutor().execute(() -> {
            List<Task> tasksWithReminders = AppDatabase.getInstance(context)
                    .taskDao()
                    .getTasksWithReminders();

            for (Task task : tasksWithReminders) {
                if (task.getReminderMillis() > System.currentTimeMillis()) {
                    NotificationHelper.scheduleReminder(context, task);
                }
            }
        });
    }
}
