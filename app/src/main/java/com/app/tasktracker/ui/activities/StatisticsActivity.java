package com.app.tasktracker.ui.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.app.tasktracker.R;
import com.app.tasktracker.viewmodel.TaskViewModel;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {

    private TaskViewModel viewModel;
    private TextView textTotal, textCompleted, textPending, textRate;
    private PieChart pieChart;

    private int totalCount = 0;
    private int completedCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Statistics");
        }

        viewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        textTotal = findViewById(R.id.text_total_tasks);
        textCompleted = findViewById(R.id.text_completed_tasks);
        textPending = findViewById(R.id.text_pending_tasks);
        textRate = findViewById(R.id.text_completion_rate);
        pieChart = findViewById(R.id.pie_chart);

        viewModel.getTotalCount().observe(this, total -> {
            totalCount = total != null ? total : 0;
            updateStats();
        });

        viewModel.getCompletedCount().observe(this, completed -> {
            completedCount = completed != null ? completed : 0;
            updateStats();
        });
    }

    private void updateStats() {
        int pending = totalCount - completedCount;
        float rate = totalCount > 0 ? (completedCount * 100f / totalCount) : 0f;

        textTotal.setText("Total Tasks: " + totalCount);
        textCompleted.setText("Completed: " + completedCount);
        textPending.setText("Pending: " + pending);
        textRate.setText(String.format("Completion Rate: %.1f%%", rate));

        updateChart(completedCount, pending);
    }

    private void updateChart(int completed, int pending) {
        List<PieEntry> entries = new ArrayList<>();
        if (completed > 0) entries.add(new PieEntry(completed, "Completed"));
        if (pending > 0) entries.add(new PieEntry(pending, "Pending"));
        if (entries.isEmpty()) entries.add(new PieEntry(1, "No tasks yet"));

        PieDataSet dataSet = new PieDataSet(entries, "Task Status");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(14f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setEntryLabelTextSize(12f);
        pieChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
