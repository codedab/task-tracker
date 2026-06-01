package com.app.tasktracker.ui.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.app.tasktracker.R;
import com.app.tasktracker.database.entity.Task;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.isCompleted() == newItem.isCompleted()
                    && oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getDueDateMillis() == newItem.getDueDateMillis();
        }
    };

    private OnTaskInteractionListener listener;

    public TaskAdapter(OnTaskInteractionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = getItem(position);
        holder.bind(task);
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox checkboxComplete;
        private final TextView textTitle;
        private final TextView textDueDate;
        private final ImageButton btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkboxComplete = itemView.findViewById(R.id.checkbox_complete);
            textTitle = itemView.findViewById(R.id.text_task_title);
            textDueDate = itemView.findViewById(R.id.text_due_date);
            btnDelete = itemView.findViewById(R.id.btn_delete_task);
        }

        void bind(Task task) {
            textTitle.setText(task.getTitle());
            checkboxComplete.setChecked(task.isCompleted());

            // Strikethrough if completed
            if (task.isCompleted()) {
                textTitle.setPaintFlags(textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                textTitle.setPaintFlags(textTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }

            // Due date
            if (task.getDueDateMillis() > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                textDueDate.setText("Due: " + sdf.format(new Date(task.getDueDateMillis())));
                textDueDate.setVisibility(View.VISIBLE);
            } else {
                textDueDate.setVisibility(View.GONE);
            }

            checkboxComplete.setOnClickListener(v -> {
                if (listener != null) listener.onTaskChecked(task);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTaskClicked(task);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onTaskDeleted(task);
            });
        }
    }

    public interface OnTaskInteractionListener {
        void onTaskChecked(Task task);
        void onTaskClicked(Task task);
        void onTaskDeleted(Task task);
    }
}
