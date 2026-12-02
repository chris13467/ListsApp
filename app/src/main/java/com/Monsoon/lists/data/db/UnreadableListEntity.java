package com.Monsoon.lists.data.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * A list that couldn't be loaded, kept exactly as it was saved so nothing is lost. The app skips
 * it and carries on; a later version (or a fix to DataJson.upgradeList) can bring it back.
 */
@Entity(tableName = "unreadable_lists")
public class UnreadableListEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String type = "";

    @NonNull
    public String name = "";

    @ColumnInfo(name = "data_version")
    public int dataVersion;

    @NonNull
    public String data = "";

    /** Why it couldn't be read. */
    @NonNull
    public String error = "";

    @ColumnInfo(name = "set_aside_at")
    public long setAsideAt;
}
