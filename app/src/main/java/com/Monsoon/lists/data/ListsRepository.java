package com.Monsoon.lists.data;

import android.content.Context;
import android.util.Log;

import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.Settings;
import com.Monsoon.lists.data.db.ListEntity;
import com.Monsoon.lists.data.db.ListsDao;
import com.Monsoon.lists.data.db.ListsDatabase;
import com.Monsoon.lists.data.db.SettingsEntity;
import com.Monsoon.lists.data.db.UnreadableListEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

/** Loads and saves the user's lists and settings in the Room database. */
public final class ListsRepository {
    private static final String TAG = "ListsRepository";

    private final ListsDao dao;
    private final ExecutorService writer = Executors.newSingleThreadExecutor();
    private final AtomicReference<PendingSave> pending = new AtomicReference<>();

    private static final class PendingSave {
        final List<ListEntity> lists;
        final SettingsEntity settings;
        PendingSave(List<ListEntity> lists, SettingsEntity settings) {
            this.lists = lists;
            this.settings = settings;
        }
    }

    public ListsRepository(Context context) {
        dao = ListsDatabase.get(context).dao();
    }

    /** True once data has been saved to the database at least once. */
    public boolean hasData() {
        return dao.settingsRowCount() > 0;
    }

    /**
     * Loads everything. Lists that can't be read are moved to the unreadable_lists table (so the
     * next save doesn't lose them) and left out of the result.
     */
    public ListsCodec.Loaded load() {
        ListsCodec.Loaded loaded = ListsCodec.fromRows(dao.getLists(), dao.getSettings());
        for (UnreadableListEntity bad : loaded.unreadable) {
            Log.e(TAG, "Couldn't load list '" + bad.name + "' (" + bad.type + "): " + bad.error);
            dao.insertUnreadable(bad);
        }
        return loaded;
    }

    /**
     * Saves on a background thread. The data is converted to rows right away on the calling
     * thread, so later changes to the objects can't race with the write. Saves that pile up
     * while one is running are merged into one.
     */
    public void saveAsync(ListOfLists lists, Settings settings) {
        PendingSave save = new PendingSave(ListsCodec.toRows(lists), ListsCodec.toRow(settings));
        if (pending.getAndSet(save) != null) return;
        writer.execute(() -> {
            PendingSave latest = pending.getAndSet(null);
            if (latest == null) return;
            try {
                dao.replaceAll(latest.lists, latest.settings);
            } catch (RuntimeException e) {
                Log.e(TAG, "Save failed", e);
            }
        });
    }

    /** Saves before returning, after any background save still queued. */
    public void saveNow(ListOfLists lists, Settings settings) {
        PendingSave save = new PendingSave(ListsCodec.toRows(lists), ListsCodec.toRow(settings));
        try {
            writer.submit(() -> {
                dao.replaceAll(save.lists, save.settings);
            }).get();
        } catch (Exception e) {
            throw new RuntimeException("Save failed", e);
        }
    }
}
