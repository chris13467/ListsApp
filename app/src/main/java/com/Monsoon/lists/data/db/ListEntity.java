package com.Monsoon.lists.data.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * One user list. The list's contents are stored as JSON (see DataJson) so that changes to the
 * list and item classes don't need a database migration; {@link #dataVersion} records which
 * shape the JSON was written in so it can be upgraded when read.
 */
@Entity(tableName = "lists")
public class ListEntity {
    /** Position on the main screen, 0 = first. */
    @PrimaryKey
    public int position;

    /** The list's type tag from DataJson.listTypes(), e.g. "BookList". For reference/debugging. */
    @NonNull
    @ColumnInfo(name = "type")
    public String type = "";

    @NonNull
    public String name = "";

    @ColumnInfo(name = "data_version")
    public int dataVersion;

    @NonNull
    public String data = "{}";
}
