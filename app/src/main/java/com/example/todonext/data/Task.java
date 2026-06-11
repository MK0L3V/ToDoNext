package com.example.todonext.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    @ColumnInfo(name = "title")
    public String title = "";

    @ColumnInfo(name = "description")
    public String description = "";

    public Task() {
    }

    @Ignore
    public Task(@NonNull String title, String description) {
        this.title = title;
        this.description = description;
    }
}
