package com.example.todonext;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todonext.data.AppDatabase;
import com.example.todonext.data.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private AppDatabase db;
    private TextInputLayout titleLayout;
    private TextInputEditText titleInput;
    private TextInputEditText descriptionInput;

    private int taskId = -1;
    private Task existingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        db = AppDatabase.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        titleLayout = findViewById(R.id.layout_title);
        titleInput = findViewById(R.id.input_title);
        descriptionInput = findViewById(R.id.input_description);
        MaterialButton saveButton = findViewById(R.id.button_save);

        toolbar.setNavigationOnClickListener(v -> finish());

        taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        boolean editing = taskId != -1;
        toolbar.setTitle(editing ? R.string.edit_task_title : R.string.new_task_title);
        if (editing) {
            loadExistingTask();
        }

        titleInput.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                titleLayout.setError(null);
            }
        });

        saveButton.setOnClickListener(v -> save());
    }

    private void loadExistingTask() {
        AppDatabase.databaseExecutor.execute(() -> {
            final Task task = db.taskDao().getById(taskId);
            runOnUiThread(() -> {
                if (task == null) {
                    finish();
                    return;
                }
                existingTask = task;
                titleInput.setText(task.title);
                descriptionInput.setText(task.description);
            });
        });
    }

    private void save() {
        String title = titleInput.getText() == null ? "" : titleInput.getText().toString().trim();
        String description = descriptionInput.getText() == null
                ? "" : descriptionInput.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            titleLayout.setError(getString(R.string.error_title_required));
            titleInput.requestFocus();
            return;
        }

        final boolean editing = existingTask != null;
        final Task task = editing ? existingTask : new Task();
        task.title = title;
        task.description = description;

        AppDatabase.databaseExecutor.execute(() -> {
            if (editing) {
                db.taskDao().update(task);
            } else {
                db.taskDao().insert(task);
            }
            runOnUiThread(() -> {
                Toast.makeText(this,
                        editing ? R.string.updated : R.string.saved,
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private abstract static class SimpleWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
