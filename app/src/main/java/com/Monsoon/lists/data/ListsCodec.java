package com.Monsoon.lists.data;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.Settings;
import com.Monsoon.lists.data.db.ListEntity;
import com.Monsoon.lists.data.db.SettingsEntity;
import com.Monsoon.lists.data.db.UnreadableListEntity;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between the in-memory data (ListOfLists + Settings) and database rows.
 * Kept free of Android and Room calls so it can be unit tested on the JVM.
 *
 * Reading never throws: a list that can't be read is returned in {@link Loaded#unreadable}
 * (unchanged, so it can be kept) and the rest still load. Unreadable settings fall back to
 * defaults.
 */
public final class ListsCodec {
    private ListsCodec() {}

    public static final class Loaded {
        public final ListOfLists lists;
        public final Settings settings;
        public final List<UnreadableListEntity> unreadable;
        /** True when the settings row was missing or couldn't be read and defaults were used. */
        public final boolean settingsReset;

        Loaded(ListOfLists lists, Settings settings, List<UnreadableListEntity> unreadable, boolean settingsReset) {
            this.lists = lists;
            this.settings = settings;
            this.unreadable = unreadable;
            this.settingsReset = settingsReset;
        }
    }

    public static List<ListEntity> toRows(ListOfLists lists) {
        Gson gson = DataJson.gson();
        PolymorphicTypeAdapterFactory<baseList> types = DataJson.listTypes();
        List<ListEntity> rows = new ArrayList<>();
        int position = 0;
        for (BaseListItem item : lists.getList()) {
            if (!(item instanceof ListOfListsWrapper)) continue;
            baseList list = ((ListOfListsWrapper) item).getList();
            if (list == null) continue;
            ListEntity row = new ListEntity();
            row.position = position++;
            String tag = types.tagFor(list.getClass());
            row.type = tag == null ? list.getClass().getSimpleName() : tag;
            row.name = list.getName() == null ? "" : list.getName();
            row.dataVersion = DataJson.DATA_VERSION;
            row.data = gson.toJson(list, baseList.class);
            rows.add(row);
        }
        return rows;
    }

    public static SettingsEntity toRow(Settings settings) {
        SettingsEntity row = new SettingsEntity();
        row.dataVersion = DataJson.DATA_VERSION;
        row.data = DataJson.gson().toJson(settings, Settings.class);
        return row;
    }

    public static Loaded fromRows(List<ListEntity> rows, SettingsEntity settingsRow) {
        Gson gson = DataJson.gson();

        Settings settings = null;
        if (settingsRow != null && settingsRow.dataVersion <= DataJson.DATA_VERSION) {
            try {
                JsonObject json = JsonParser.parseString(settingsRow.data).getAsJsonObject();
                DataJson.upgradeSettings(json, settingsRow.dataVersion);
                settings = gson.fromJson(json, Settings.class);
            } catch (RuntimeException ignored) {
                // Falls through to defaults below.
            }
        }
        boolean settingsReset = settings == null;
        if (settings == null) settings = new Settings();

        ListOfLists lists = new ListOfLists(settings);
        List<UnreadableListEntity> unreadable = new ArrayList<>();
        for (ListEntity row : rows) {
            try {
                if (row.dataVersion > DataJson.DATA_VERSION) {
                    throw new IllegalStateException("Saved by a newer version of the app (data version "
                            + row.dataVersion + ", this app reads up to " + DataJson.DATA_VERSION + ")");
                }
                JsonElement parsed = JsonParser.parseString(row.data);
                if (!parsed.isJsonObject()) throw new IllegalStateException("Not a JSON object");
                JsonObject json = parsed.getAsJsonObject();
                DataJson.upgradeList(json, row.dataVersion);
                baseList list = gson.fromJson(json, baseList.class);
                if (list == null) throw new IllegalStateException("Empty list data");
                lists.getList().add(new ListOfListsWrapper(list));
            } catch (RuntimeException e) {
                UnreadableListEntity bad = new UnreadableListEntity();
                bad.type = row.type;
                bad.name = row.name;
                bad.dataVersion = row.dataVersion;
                bad.data = row.data;
                bad.error = String.valueOf(e);
                bad.setAsideAt = System.currentTimeMillis();
                unreadable.add(bad);
            }
        }
        lists.relinkAfterRestore(settings);
        return new Loaded(lists, settings, unreadable, settingsReset);
    }
}
