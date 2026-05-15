package com.sence.work13;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "task_list_prefs";
    private static final String KEY_TASKS = "tasks";

    private final List<TaskItem> taskItems = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private EditText taskInput;
    private TextView taskCountView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskInput = findViewById(R.id.taskInput);
        taskCountView = findViewById(R.id.taskCountView);
        ListView taskListView = findViewById(R.id.taskListView);
        Button addButton = findViewById(R.id.addButton);
        Button clearButton = findViewById(R.id.clearButton);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        taskListView.setAdapter(adapter);

        loadTasks();
        refreshList();

        addButton.setOnClickListener(view -> addTask());
        clearButton.setOnClickListener(view -> clearTasks());
        taskInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask();
                return true;
            }
            return false;
        });

        taskListView.setOnItemLongClickListener((parent, view, position, id) -> {
            taskItems.remove(position);
            saveTasks();
            refreshList();
            Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private void addTask() {
        String content = taskInput.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, R.string.empty_task_hint, Toast.LENGTH_SHORT).show();
            return;
        }

        taskItems.add(0, new TaskItem(System.currentTimeMillis(), content));
        taskInput.setText("");
        saveTasks();
        refreshList();
    }

    private void clearTasks() {
        if (taskItems.isEmpty()) {
            Toast.makeText(this, R.string.no_tasks_to_clear, Toast.LENGTH_SHORT).show();
            return;
        }

        taskItems.clear();
        saveTasks();
        refreshList();
        Toast.makeText(this, R.string.tasks_cleared, Toast.LENGTH_SHORT).show();
    }

    private void loadTasks() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedTasks = preferences.getString(KEY_TASKS, "");
        taskItems.clear();

        if (savedTasks == null || savedTasks.isEmpty()) {
            return;
        }

        String[] lines = savedTasks.split("\n");
        for (String line : lines) {
            TaskItem item = TaskItem.fromStorageLine(line);
            if (item != null) {
                taskItems.add(item);
            }
        }
    }

    private void saveTasks() {
        StringBuilder builder = new StringBuilder();
        for (TaskItem item : taskItems) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(item.toStorageLine());
        }

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_TASKS, builder.toString())
                .apply();
    }

    private void refreshList() {
        SimpleDateFormat formatter = new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault());
        List<String> displayItems = new ArrayList<>();

        for (TaskItem item : taskItems) {
            displayItems.add(formatter.format(new Date(item.getCreatedAt())) + "  " + item.getContent());
        }

        adapter.clear();
        adapter.addAll(displayItems);
        adapter.notifyDataSetChanged();
        taskCountView.setText(getString(R.string.task_count, taskItems.size()));
    }
}
