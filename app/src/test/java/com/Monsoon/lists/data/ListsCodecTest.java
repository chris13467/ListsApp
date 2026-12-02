package com.Monsoon.lists.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.BookSeriesItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.ListItems.NumberedItem;
import com.Monsoon.lists.ListItems.TodoItem;
import com.Monsoon.lists.Lists.BasicList;
import com.Monsoon.lists.Lists.BookList;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.Lists.TodoList;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.Settings;
import com.Monsoon.lists.data.db.ListEntity;
import com.Monsoon.lists.data.db.SettingsEntity;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Tags;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

public class ListsCodecTest {

    private static baseList listAt(ListOfLists lists, int i) {
        return ((ListOfListsWrapper) lists.getList().get(i)).getList();
    }

    private static ListOfLists sample(Settings settings) {
        ListOfLists lists = new ListOfLists(settings);
        lists.CreateList(Constants.TODO, "Chores").addItem(new TodoItem("Wash car"));
        Tags tags = new Tags();
        tags.addTag("fantasy");
        BookItem book = new BookItem("The Hobbit", tags);
        book.setReleaseDate(LocalDate.of(1937, 9, 21));
        lists.CreateList(Constants.BOOK, "To read").addItem(book);
        BookSeriesItem series = new BookSeriesItem("Stormlight");
        series.addBook(new BookItem("The Way of Kings", new Tags()));
        lists.CreateList(Constants.BOOK_SERIES, "Series").addItem(series);
        lists.CreateList(Constants.EXPENSE_LIST, "Money");
        lists.CreateList(Constants.NUMBERED, "Movies").addItem(new NumberedItem("Alien", 0));
        return lists;
    }

    /** Edits one row's JSON the way an older app version might have written it. */
    private interface JsonEdit { void apply(JsonObject list); }

    private static void edit(ListEntity row, JsonEdit e) {
        JsonObject json = JsonParser.parseString(row.data).getAsJsonObject();
        e.apply(json);
        row.data = json.toString();
    }

    @Test
    public void roundTripThroughRows() {
        Settings settings = new Settings();
        settings.getUserTages().addTag("fantasy");
        ListOfLists original = sample(settings);

        List<ListEntity> rows = ListsCodec.toRows(original);
        assertEquals(5, rows.size());
        assertEquals("TodoList", rows.get(0).type);
        assertEquals("Chores", rows.get(0).name);
        assertEquals(DataJson.DATA_VERSION, rows.get(0).dataVersion);
        assertEquals(4, rows.get(4).position);

        ListsCodec.Loaded loaded = ListsCodec.fromRows(rows, ListsCodec.toRow(settings));
        assertTrue(loaded.unreadable.isEmpty());
        assertFalse(loaded.settingsReset);
        assertTrue(loaded.settings.getUserTages().getList().contains("fantasy"));
        assertEquals(5, loaded.lists.getList().size());
        assertTrue(listAt(loaded.lists, 0) instanceof TodoList);
        assertTrue(listAt(loaded.lists, 1) instanceof BookList);
        assertTrue(listAt(loaded.lists, 2) instanceof BookSeriesList);
        assertTrue(listAt(loaded.lists, 3) instanceof ExpenseList);
        BookItem book = (BookItem) listAt(loaded.lists, 1).getList().get(0);
        assertEquals(LocalDate.of(1937, 9, 21), book.getReleaseDate());
        assertSame(listAt(loaded.lists, 0), loaded.lists.getCurrentList());

        // Saving the loaded data again gives identical rows.
        List<ListEntity> again = ListsCodec.toRows(loaded.lists);
        for (int i = 0; i < rows.size(); i++) assertEquals(rows.get(i).data, again.get(i).data);
    }

    @Test
    public void oldDataWithMissingFieldsLoadsWithDefaults() {
        Settings settings = new Settings();
        List<ListEntity> rows = ListsCodec.toRows(sample(settings));
        // As if these fields didn't exist when the data was saved.
        edit(rows.get(0), j -> { j.remove("name_"); j.remove("listType_"); });
        edit(rows.get(1), j -> j.getAsJsonArray("items_").get(0).getAsJsonObject().remove("tags"));
        edit(rows.get(2), j -> {
            JsonObject s = j.getAsJsonArray("items_").get(0).getAsJsonObject();
            s.remove("booksInSeries");
            s.remove("upcomingBooks");
        });
        edit(rows.get(3), j -> { j.remove("items_"); j.remove("bills"); j.remove("debts"); });
        edit(rows.get(4), j -> j.getAsJsonArray("items_").get(0).getAsJsonObject().remove("contents_"));

        ListsCodec.Loaded loaded = ListsCodec.fromRows(rows, ListsCodec.toRow(settings));
        assertTrue(loaded.unreadable.isEmpty());

        baseList todo = listAt(loaded.lists, 0);
        assertEquals("", todo.getName());
        assertEquals(Constants.TODO, todo.getListType());
        assertNotNull(((BookItem) listAt(loaded.lists, 1).getList().get(0)).getTags().getList());
        BookSeriesItem series = (BookSeriesItem) listAt(loaded.lists, 2).getList().get(0);
        // The nested book lists were missing; loading the series must still work.
        assertEquals("Stormlight", series.getContents());
        ExpenseList money = (ExpenseList) listAt(loaded.lists, 3);
        assertNotNull(money.getBills());
        assertNotNull(money.getDebts());
        assertEquals("", listAt(loaded.lists, 4).getList().get(0).getContents());
    }

    @Test
    public void unknownListTypeLoadsAsBasicListWithMatchingTypeString() {
        Settings settings = new Settings();
        List<ListEntity> rows = ListsCodec.toRows(sample(settings));
        edit(rows.get(4), j -> j.addProperty("_type", "SomeListFromTheFuture"));

        ListsCodec.Loaded loaded = ListsCodec.fromRows(rows, ListsCodec.toRow(settings));
        baseList list = listAt(loaded.lists, 4);
        assertTrue(list instanceof BasicList);
        assertEquals(Constants.BASIC, list.getListType());
        assertEquals("Movies", list.getName());
        assertEquals("Alien", list.getList().get(0).getContents());
    }

    @Test
    public void unreadableListsAreSetAsideAndTheRestLoad() {
        Settings settings = new Settings();
        List<ListEntity> rows = ListsCodec.toRows(sample(settings));
        rows.get(1).data = "{ this is not json";
        rows.get(3).dataVersion = DataJson.DATA_VERSION + 1;

        ListsCodec.Loaded loaded = ListsCodec.fromRows(rows, ListsCodec.toRow(settings));
        assertEquals(3, loaded.lists.getList().size());
        assertEquals("Chores", listAt(loaded.lists, 0).getName());
        assertEquals("Series", listAt(loaded.lists, 1).getName());
        assertEquals("Movies", listAt(loaded.lists, 2).getName());

        assertEquals(2, loaded.unreadable.size());
        assertEquals("To read", loaded.unreadable.get(0).name);
        assertEquals("{ this is not json", loaded.unreadable.get(0).data);
        assertEquals("Money", loaded.unreadable.get(1).name);
        assertTrue(loaded.unreadable.get(1).error.contains("newer version"));
    }

    @Test
    public void badSettingsFallBackToDefaults() {
        SettingsEntity bad = new SettingsEntity();
        bad.dataVersion = 1;
        bad.data = "[1,2,3]";
        ListsCodec.Loaded loaded = ListsCodec.fromRows(ListsCodec.toRows(sample(new Settings())), bad);
        assertTrue(loaded.settingsReset);
        assertNotNull(loaded.settings.getUserTages());
        assertEquals(5, loaded.lists.getList().size());

        ListsCodec.Loaded none = ListsCodec.fromRows(ListsCodec.toRows(sample(new Settings())), null);
        assertTrue(none.settingsReset);
    }

    @Test
    public void nullItemsInsideAListAreDropped() {
        Settings settings = new Settings();
        List<ListEntity> rows = ListsCodec.toRows(sample(settings));
        edit(rows.get(0), j -> j.getAsJsonArray("items_").add(com.google.gson.JsonNull.INSTANCE));
        ListsCodec.Loaded loaded = ListsCodec.fromRows(rows, ListsCodec.toRow(settings));
        for (BaseListItem item : listAt(loaded.lists, 0).getList()) assertNotNull(item);
        assertEquals(1, listAt(loaded.lists, 0).getList().size());
    }
}
