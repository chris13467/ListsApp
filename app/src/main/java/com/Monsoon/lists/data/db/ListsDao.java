package com.Monsoon.lists.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public abstract class ListsDao {

    @Query("SELECT * FROM lists ORDER BY position")
    public abstract List<ListEntity> getLists();

    @Query("SELECT * FROM settings WHERE id = 0")
    public abstract SettingsEntity getSettings();

    @Query("SELECT COUNT(*) FROM settings")
    public abstract int settingsRowCount();

    @Query("SELECT COUNT(*) FROM unreadable_lists")
    public abstract int unreadableCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract void insertLists(List<ListEntity> lists);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract void insertSettings(SettingsEntity settings);

    @Insert
    public abstract void insertUnreadable(UnreadableListEntity list);

    @Query("DELETE FROM lists")
    protected abstract void deleteAllLists();

    /** Replaces everything in one transaction, so a crash mid-save can't leave half the lists. */
    @Transaction
    public void replaceAll(List<ListEntity> lists, SettingsEntity settings) {
        deleteAllLists();
        insertLists(lists);
        insertSettings(settings);
    }
}
