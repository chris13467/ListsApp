package com.Monsoon.lists.data;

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
import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * The one JSON setup used for both the Room database and backup files, so both read old data
 * the same tolerant way.
 *
 * HOW TO CHANGE A DATA CLASS SAFELY (baseList, an item, Settings...):
 *  - Adding a field: nothing else to do. Old data loads with the field missing; it gets a
 *    default from the no-arg constructor, or from {@link PostLoadRepairFactory} (empty
 *    lists/Tags), or set it in the class's {@link Repairable#afterLoad()}.
 *  - Removing a field: nothing to do. Old values are ignored.
 *  - Renaming a field or changing its meaning/type: bump {@link #DATA_VERSION} and add a step to
 *    {@link #upgradeList} / {@link #upgradeSettings} that rewrites the old JSON into the new shape.
 *  - New list or item class: add it to {@link #listTypes()} / {@link #itemTypes()} with a new tag.
 *    Never rename or reuse a tag.
 *  - Unknown tags load as BasicList / BaseListItem, and fields that only link to other objects
 *    in the graph (open list, open series, shared Settings) are not stored.
 */
public final class DataJson {

    /** Version of the JSON shape of one list / the settings. See the class comment. */
    public static final int DATA_VERSION = 1;

    private DataJson() {}

    private static Gson gson;

    public static synchronized Gson gson() {
        if (gson == null) {
            gson = new GsonBuilder()
                    .registerTypeAdapterFactory(listTypes())
                    .registerTypeAdapterFactory(itemTypes())
                    // After the polymorphic factories, so it wraps the concrete classes they pick.
                    .registerTypeAdapterFactory(new PostLoadRepairFactory())
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe())
                    .setExclusionStrategies(new LinkFieldExclusion())
                    .serializeSpecialFloatingPointValues()
                    .setPrettyPrinting()
                    .create();
        }
        return gson;
    }

    /**
     * Rewrites one list's JSON, saved at {@code fromVersion}, into the current shape, in place.
     * Add a step here whenever DATA_VERSION goes up.
     */
    public static void upgradeList(JsonObject list, int fromVersion) {
        // if (fromVersion < 2) { ...e.g. list.add("newName", list.remove("oldName")); ... }
    }

    /** Same as {@link #upgradeList} for the Settings object. */
    public static void upgradeSettings(JsonObject settings, int fromVersion) {
    }

    public static PolymorphicTypeAdapterFactory<baseList> listTypes() {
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

    public static PolymorphicTypeAdapterFactory<BaseListItem> itemTypes() {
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
}
