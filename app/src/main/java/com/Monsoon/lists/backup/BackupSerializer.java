package com.Monsoon.lists.backup;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.BookSeriesItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeHistoryItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeItem;
import com.Monsoon.lists.ListItems.ExpenseItems.CreditItem;
import com.Monsoon.lists.ListItems.ExpenseItems.DebtItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.ListItems.NumberedItem;
import com.Monsoon.lists.ListItems.TodoItem;
import com.Monsoon.lists.Lists.BasicList;
import com.Monsoon.lists.Lists.BookList;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.Lists.Expense.BudgetList;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.Lists.NumberedList;
import com.Monsoon.lists.Lists.TodoList;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.Settings;
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Turns the app's data (the ListOfLists and Settings) into a JSON backup and back.
 *
 * Kept free of Android classes so it can be unit tested on the JVM.
 *
 * Format notes, so old backups stay readable as the classes change:
 *  - The top-level object carries "formatVersion". Bump FORMAT_VERSION only when the JSON shape
 *    changes in a way older code can't read, and add the upgrade step in {@link #upgrade}.
 *  - Polymorphic lists/items carry a "_type" tag from the tables in {@link #listTypes()} and
 *    {@link #itemTypes()}. Tags are fixed strings, not class names, so renaming a class doesn't
 *    break old backups. Never reuse or rename a tag; add a new one instead.
 *  - Unknown tags fall back to BasicList / BaseListItem instead of failing, so the user keeps at
 *    least the names and contents.
 *  - Fields that only point at other objects in the graph (the open list, the open book series,
 *    the shared Settings) are not written; they are re-linked after loading.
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

    /** Thrown when a file can't be read as a backup. The message is safe to show the user. */
    public static final class BackupFormatException extends Exception {
        public BackupFormatException(String message) { super(message); }
        public BackupFormatException(String message, Throwable cause) { super(message, cause); }
    }

    public static String toJson(ListOfLists lists, Settings settings,
                                int appVersionCode, String appVersionName) {
        Gson gson = gson();
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT_NAME);
        root.addProperty("formatVersion", FORMAT_VERSION);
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
            if (!parsed.isJsonObject()) throw new BackupFormatException("This file isn't a Lists backup.");
            root = parsed.getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            throw new BackupFormatException("This file isn't a Lists backup.", e);
        }
        if (!root.has("format") || !FORMAT_NAME.equals(optString(root, "format"))) {
            throw new BackupFormatException("This file isn't a Lists backup.");
        }
        int version = optInt(root, "formatVersion", 0);
        if (version > FORMAT_VERSION) {
            throw new BackupFormatException("This backup was made by a newer version of the app. Update the app to restore it.");
        }
        upgrade(root, version);

        Gson gson = gson();
        ListOfLists lists;
        Settings settings;
        try {
            settings = root.has("settings") && root.get("settings").isJsonObject()
                    ? gson.fromJson(root.get("settings"), Settings.class) : null;
            lists = gson.fromJson(root.get("lists"), ListOfLists.class);
        } catch (RuntimeException e) {
            throw new BackupFormatException("The backup file is damaged and couldn't be read.", e);
        }
        if (lists == null) throw new BackupFormatException("The backup doesn't contain any lists.");
        if (settings == null) settings = new Settings();
        lists.relinkAfterRestore(settings);

        return new Backup(version, optString(root, "createdAt"),
                optInt(root, "appVersionCode", 0), optString(root, "appVersionName"),
                lists, settings);
    }

    /** Upgrades an older backup's JSON in place to the current FORMAT_VERSION. Nothing to do yet. */
    private static void upgrade(JsonObject root, int fromVersion) {
        // Example for the future:
        // if (fromVersion < 2) { ...rename/move fields in root... }
    }

    static PolymorphicTypeAdapterFactory<baseList> listTypes() {
        return new PolymorphicTypeAdapterFactory<>(baseList.class, BasicList.class)
                .register("ListOfLists", ListOfLists.class)
                .register("BasicList", BasicList.class)
                .register("TodoList", TodoList.class)
                .register("NumberedList", NumberedList.class)
                .register("BookList", BookList.class)
                .register("BookSeriesList", BookSeriesList.class)
                .register("ExpenseList", ExpenseList.class)
                .register("BudgetList", BudgetList.class);
    }

    static PolymorphicTypeAdapterFactory<BaseListItem> itemTypes() {
        return new PolymorphicTypeAdapterFactory<>(BaseListItem.class, BaseListItem.class)
                .register("BaseListItem", BaseListItem.class)
                .register("ListOfListsWrapper", ListOfListsWrapper.class)
                .register("TodoItem", TodoItem.class)
                .register("NumberedItem", NumberedItem.class)
                .register("BookItem", BookItem.class)
                .register("BookSeriesItem", BookSeriesItem.class)
                .register("ExpenseItem", ExpenseItem.class)
                .register("DebtItem", DebtItem.class)
                .register("CreditItem", CreditItem.class)
                .register("ChargeItem", ChargeItem.class)
                .register("ChargeHistoryItem", ChargeHistoryItem.class);
    }

    static Gson gson() {
        return new GsonBuilder()
                .registerTypeAdapterFactory(listTypes())
                .registerTypeAdapterFactory(itemTypes())
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe())
                .setExclusionStrategies(new LinkFieldExclusion())
                .serializeSpecialFloatingPointValues()
                .setPrettyPrinting()
                .create();
    }

    /** Skips fields that point at objects stored elsewhere in the graph. */
    private static final class LinkFieldExclusion implements ExclusionStrategy {
        @Override
        public boolean shouldSkipField(FieldAttributes f) {
            Class<?> owner = f.getDeclaringClass();
            String name = f.getName();
            if (owner == ListOfLists.class) return name.equals("CurrentList") || name.equals("settings");
            if (owner == BookSeriesList.class) return name.equals("currentItem");
            if (owner == baseList.class) return name.equals("currentItem_");
            return false;
        }

        @Override
        public boolean shouldSkipClass(Class<?> clazz) { return false; }
    }

    /** Dates as ISO strings ("2026-12-02"); an unparseable date reads as null instead of failing. */
    private static final class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate value) throws IOException {
            out.value(value.toString());
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            if (in.peek() != JsonToken.STRING) {
                in.skipValue();
                return null;
            }
            try {
                return LocalDate.parse(in.nextString());
            } catch (DateTimeParseException e) {
                return null;
            }
        }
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
