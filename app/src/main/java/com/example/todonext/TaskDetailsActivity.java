package com.example.todonext;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todonext.data.AppDatabase;
import com.example.todonext.data.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

public class TaskDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private AppDatabase db;
    private TextView titleView;
    private TextView descriptionView;

    private int taskId = -1;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        db = AppDatabase.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        titleView = findViewById(R.id.text_title);
        descriptionView = findViewById(R.id.text_description);
        ExtendedFloatingActionButton shareFab = findViewById(R.id.fab_share);

        taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        if (taskId == -1) {
            finish();
            return;
        }

        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_details);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_edit) {
                openEditor();
                return true;
            } else if (id == R.id.action_delete) {
                confirmDelete();
                return true;
            }
            return false;
        });

        shareFab.setOnClickListener(v -> shareTask());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTask();
    }

    private void loadTask() {
        AppDatabase.databaseExecutor.execute(() -> {
            final Task task = db.taskDao().getById(taskId);
            runOnUiThread(() -> {
                if (task == null) {
                    finish();
                    return;
                }
                currentTask = task;
                titleView.setText(task.title);
                if (TextUtils.isEmpty(task.description)) {
                    descriptionView.setText(R.string.no_description);
                } else {
                    descriptionView.setText(task.description);
                }
            });
        });
    }

    private void openEditor() {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra(AddTaskActivity.EXTRA_TASK_ID, taskId);
        startActivity(intent);
    }

    private void confirmDelete() {
        if (currentTask == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(R.string.delete_dialog_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> deleteTask())
                .show();
    }

    private void deleteTask() {
        final Task task = currentTask;
        if (task == null) {
            return;
        }
        AppDatabase.databaseExecutor.execute(() -> {
            db.taskDao().delete(task);
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private void shareTask() {
        if (currentTask == null) {
            return;
        }
        String description = TextUtils.isEmpty(currentTask.description)
                ? getString(R.string.no_description)
                : currentTask.description;
        String body = getString(R.string.share_template, currentTask.title, description);

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, currentTask.title);
        share.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(share, getString(R.string.share_via)));
    }
}
