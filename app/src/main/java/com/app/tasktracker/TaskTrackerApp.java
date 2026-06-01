package com.app.tasktracker;

import android.app.Application;

import com.app.tasktracker.notification.NotificationHelper;

public class TaskTrackerApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createNotificationChannel(this);
    }
}
