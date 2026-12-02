package com.Monsoon.lists.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * The app's database.
 *
 * Changing a list or item class does NOT need a new database version: list contents are JSON,
 * upgraded by DataJson.upgradeList. Only bump {@code version} when these tables' columns change,
 * and add a Migration (e.g. MIGRATION_1_2) in {@link #get}. The exported schemas in app/schemas
 * show what each version looked like.
 */
@Database(
        entities = {ListEntity.class, SettingsEntity.class, UnreadableListEntity.class},
        version = 1,
        exportSchema = true)
public abstract class ListsDatabase extends RoomDatabase {
    public static final String FILE_NAME = "lists.db";

    public abstract ListsDao dao();

    private static volatile ListsDatabase instance;

    public static ListsDatabase get(Context context) {
        if (instance == null) {
            synchronized (ListsDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), ListsDatabase.class, FILE_NAME)
                            // The data is small and the app loads it before showing anything, as it
                            // did with Lists.dat. Saves go through a background thread (ListsRepository).
                            .allowMainThreadQueries()
                            // .addMigrations(...) when the table version goes up.
                            .build();
                }
            }
        }
        return instance;
    }
}
