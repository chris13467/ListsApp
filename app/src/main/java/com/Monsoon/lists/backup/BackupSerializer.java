package com.Monsoon.lists.backup;

import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.Settings;
import com.Monsoon.lists.data.DataJson;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.time.Instant;

/**
 * Turns the app's data (the ListOfLists and Settings) into a JSON backup and back.
 *
 * Kept free of Android classes so it can be unit tested on the JVM.
 *
 * Two version numbers are stored:
 *  - "formatVersion": the shape of the backup file itself (envelope fields). Bump
 *    FORMAT_VERSION only when that changes, and add the step in {@link #upgrade}.
 *  - "dataVersion": the shape of each list and the settings, shared with the Room database.
 *    Older data is brought up to date by {@link DataJson#upgradeList} before it's read.
 * See {@link DataJson} for how list/item JSON stays readable as classes change.
 */
public final class BackupSerializer {

    public static final String FORMAT_NAME = "ListsApp backup";
    public static final int FORMAT_VERSION = 1;

    private BackupSerializer() {}

    /** What a backup holds once it's been read back. */
    public static final class Backup {
        public final int formatVersion;
        public final String createdAt;
        public final int appVersionCode;
        public final String appVersionName;
        public final ListOfLists lists;
        public final Settings settings;

        Backup(int formatVersion, String createdAt, int appVersionCode, String appVersionName,
               ListOfLists lists, Settings settings) {
            this.formatVersion = formatVersion;
            this.createdAt = createdAt;
            this.appVersionCode = appVersionCode;
            this.appVersionName = appVersionName;
            this.lists = lists;
            this.settings = settings;
        }

        public int listCount() {
            return lists.getList() == null ? 0 : lists.getList().size();
        }
    }

    /**
     * Thrown when a file can't be read as a backup. The message is English, for logs and tests;
     * show the user the string resource for {@link #reason} instead.
     */
    public static final class BackupFormatException extends Exception {
        public enum Reason { NOT_A_BACKUP, TOO_NEW, DAMAGED, NO_LISTS }

        public final Reason reason;

        public BackupFormatException(Reason reason, String message) {
            super(message);
            this.reason = reason;
        }
        public BackupFormatException(Reason reason, String message, Throwable cause) {
            super(message, cause);
            this.reason = reason;
        }
    }

    public static String toJson(ListOfLists lists, Settings settings,
                                int appVersionCode, String appVersionName) {
        Gson gson = DataJson.gson();
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT_NAME);
        root.addProperty("formatVersion", FORMAT_VERSION);
        root.addProperty("dataVersion", DataJson.DATA_VERSION);
        root.addProperty("createdAt", Instant.now().toString());
        root.addProperty("appVersionCode", appVersionCode);
        root.addProperty("appVersionName", appVersionName);
        root.add("settings", gson.toJsonTree(settings, Settings.class));
        root.add("lists", gson.toJsonTree(lists, ListOfLists.class));
        return gson.toJson(root);
    }

    public static Backup fromJson(String json) throws BackupFormatException {
        JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) throw new BackupFormatException(BackupFormatException.Reason.NOT_A_BACKUP, "This file isn't a Lists backup.");
            root = parsed.getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            throw new BackupFormatException(BackupFormatException.Reason.NOT_A_BACKUP, "This file isn't a Lists backup.", e);
        }
        if (!root.has("format") || !FORMAT_NAME.equals(optString(root, "format"))) {
            throw new BackupFormatException(BackupFormatException.Reason.NOT_A_BACKUP, "This file isn't a Lists backup.");
        }
        int version = optInt(root, "formatVersion", 0);
        if (version > FORMAT_VERSION) {
            throw new BackupFormatException(BackupFormatException.Reason.TOO_NEW, "This backup was made by a newer version of the app. Update the app to restore it.");
        }
        upgrade(root, version);
        int dataVersion = optInt(root, "dataVersion", 1);
        if (dataVersion > DataJson.DATA_VERSION) {
            throw new BackupFormatException(BackupFormatException.Reason.TOO_NEW, "This backup was made by a newer version of the app. Update the app to restore it.");
        }
        upgradeData(root, dataVersion);

        Gson gson = DataJson.gson();
        ListOfLists lists;
        Settings settings;
        try {
            settings = root.has("settings") && root.get("settings").isJsonObject()
                    ? gson.fromJson(root.get("settings"), Settings.class) : null;
            lists = gson.fromJson(root.get("lists"), ListOfLists.class);
        } catch (RuntimeException e) {
            throw new BackupFormatException(BackupFormatException.Reason.DAMAGED, "The backup file is damaged and couldn't be read.", e);
        }
        if (lists == null) throw new BackupFormatException(BackupFormatException.Reason.NO_LISTS, "The backup doesn't contain any lists.");
        if (settings == null) settings = new Settings();
        lists.relinkAfterRestore(settings);

        return new Backup(version, optString(root, "createdAt"),
                optInt(root, "appVersionCode", 0), optString(root, "appVersionName"),
                lists, settings);
    }

    /** Runs the data upgrades on the settings and on each list inside the backup. */
    private static void upgradeData(JsonObject root, int fromVersion) {
        if (fromVersion == DataJson.DATA_VERSION) return;
        JsonElement settings = root.get("settings");
        if (settings != null && settings.isJsonObject()) {
            DataJson.upgradeSettings(settings.getAsJsonObject(), fromVersion);
        }
        JsonElement lists = root.get("lists");
        if (lists == null || !lists.isJsonObject()) return;
        JsonElement items = lists.getAsJsonObject().get("items_");
        if (items == null || !items.isJsonArray()) return;
        for (JsonElement wrapper : (JsonArray) items) {
            if (!wrapper.isJsonObject()) continue;
            JsonElement list = wrapper.getAsJsonObject().get("list");
            if (list != null && list.isJsonObject()) DataJson.upgradeList(list.getAsJsonObject(), fromVersion);
        }
    }

    /** Upgrades an older backup's envelope in place to the current FORMAT_VERSION. Nothing to do yet. */
    private static void upgrade(JsonObject root, int fromVersion) {
        // Example for the future:
        // if (fromVersion < 2) { ...rename/move fields in root... }
    }

    private static String optString(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e instanceof JsonPrimitive ? e.getAsString() : null;
    }

    private static int optInt(JsonObject o, String key, int fallback) {
        JsonElement e = o.get(key);
        if (e instanceof JsonPrimitive && ((JsonPrimitive) e).isNumber()) return e.getAsInt();
        return fallback;
    }
}
