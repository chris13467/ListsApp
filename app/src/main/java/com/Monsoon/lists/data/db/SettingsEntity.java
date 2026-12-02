package com.Monsoon.lists.data.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** The app's Settings, as JSON in a single row (id 0). */
@Entity(tableName = "settings")
public class SettingsEntity {
    public static final int ONLY_ROW = 0;

    @PrimaryKey
    public int id = ONLY_ROW;

    @ColumnInfo(name = "data_version")
    public int dataVersion;

    @NonNull
    public String data = "{}";
}
