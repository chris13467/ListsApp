package com.Monsoon.lists.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.BookSeriesItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeHistoryItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.ListItems.NumberedItem;
import com.Monsoon.lists.ListItems.TodoItem;
import com.Monsoon.lists.Lists.BasicList;
import com.Monsoon.lists.Lists.BookList;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.Lists.NumberedList;
import com.Monsoon.lists.Lists.TodoList;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.Settings;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Tags;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

public class BackupSerializerTest {

    private static baseList listAt(ListOfLists lists, int i) {
        return ((ListOfListsWrapper) lists.getList().get(i)).getList();
    }

    private static ListOfLists sampleData(Settings settings) {
        ListOfLists lists = new ListOfLists(settings);

        TodoList todo = (TodoList) lists.CreateList(Constants.TODO, "Chores");
        todo.addItem(new TodoItem("Wash car"));

        NumberedList numbered = (NumberedList) lists.CreateList(Constants.NUMBERED, "Movies");
        numbered.addItem(new NumberedItem("Alien", 0));

        Tags tags = new Tags();
        tags.addTag("fantasy");
        BookList books = (BookList) lists.CreateList(Constants.BOOK, "To read");
        BookItem book = new BookItem("The Hobbit", tags);
        book.setReleaseDate(LocalDate.of(1937, 9, 21));
        book.setRead(true);
        books.addItem(book);

        BookSeriesList series = (BookSeriesList) lists.CreateList(Constants.BOOK_SERIES, "Series");
        BookSeriesItem stormlight = new BookSeriesItem("Stormlight");
        stormlight.setAuthor("Sanderson");
        stormlight.addBook(new BookItem("The Way of Kings", new Tags()));
        series.addItem(stormlight);
        series.setCurrentItem(stormlight);

        ExpenseList expenses = (ExpenseList) lists.CreateList(Constants.EXPENSE_LIST, "Money");
        expenses.getBills().add(new ExpenseItem("Rent", ExpenseItem.ExpenseType.Bill, 1200.50,
                Frequency.MONTHLY, LocalDate.now().minusMonths(2), LocalDate.now().plusYears(1)));

        lists.CreateList("anything else", "Groceries").addItem(new BaseListItem("Milk"));
        return lists;
    }

    @Test
    public void roundTripKeepsEveryListTypeAndItem() throws Exception {
        Settings settings = new Settings();
        settings.getUserTages().addTag("fantasy");
        ListOfLists original = sampleData(settings);

        String json = BackupSerializer.toJson(original, settings, 3, "1.2");
        BackupSerializer.Backup backup = BackupSerializer.fromJson(json);

        assertEquals(BackupSerializer.FORMAT_VERSION, backup.formatVersion);
        assertEquals(3, backup.appVersionCode);
        assertEquals("1.2", backup.appVersionName);
        assertNotNull(backup.createdAt);
        assertTrue(backup.settings.getUserTages().getList().contains("fantasy"));

        ListOfLists lists = backup.lists;
        assertEquals(6, backup.listCount());
        assertTrue(listAt(lists, 0) instanceof TodoList);
        assertTrue(listAt(lists, 1) instanceof NumberedList);
        assertTrue(listAt(lists, 2) instanceof BookList);
        assertTrue(listAt(lists, 3) instanceof BookSeriesList);
        assertTrue(listAt(lists, 4) instanceof ExpenseList);
        assertTrue(listAt(lists, 5) instanceof BasicList);

        assertEquals("Chores", listAt(lists, 0).getName());
        assertEquals("Wash car", listAt(lists, 0).getList().get(0).getContents());
        assertTrue(listAt(lists, 0).getList().get(0) instanceof TodoItem);

        BookItem book = (BookItem) listAt(lists, 2).getList().get(0);
        assertEquals("The Hobbit", book.getContents());
        assertEquals(LocalDate.of(1937, 9, 21), book.getReleaseDate());
        assertEquals(Arrays.asList("fantasy"), book.getTags().getList());

        BookSeriesItem series = (BookSeriesItem) listAt(lists, 3).getList().get(0);
        assertEquals("Sanderson", series.getAuthor());
        assertEquals("The Way of Kings", series.getBookList().getList().get(0).getContents());
        assertNull("open series isn't stored", ((BookSeriesList) listAt(lists, 3)).getCurrentItem());

        ExpenseItem rent = (ExpenseItem) ((ExpenseList) listAt(lists, 4)).getBills().get(0);
        assertEquals(ExpenseItem.ExpenseType.Bill, rent.getExpenseType());
        ChargeHistoryItem history = rent.getChangeLog().get(0);
        assertNotNull(history);
        assertEquals(original.getList().size(), lists.getList().size());

        assertSame("open list is re-linked to the first list", listAt(lists, 0), lists.getCurrentList());

        // Writing the restored data again gives the same lists (ignoring the timestamp).
        String again = BackupSerializer.toJson(lists, backup.settings, 3, "1.2");
        assertEquals(stripCreatedAt(json), stripCreatedAt(again));
    }

    @Test
    public void unknownTypesFallBackInsteadOfFailing() throws Exception {
        Settings settings = new Settings();
        ListOfLists lists = new ListOfLists(settings);
        lists.CreateList(Constants.NUMBERED, "Movies").addItem(new NumberedItem("Alien", 0));
        String json = BackupSerializer.toJson(lists, settings, 1, "1.0")
                .replace("\"_type\": \"NumberedList\"", "\"_type\": \"SomeFutureList\"")
                .replace("\"_type\": \"NumberedItem\"", "\"_type\": \"SomeFutureItem\"");

        BackupSerializer.Backup backup = BackupSerializer.fromJson(json);
        baseList list = listAt(backup.lists, 0);
        assertTrue(list instanceof BasicList);
        assertEquals("Movies", list.getName());
        assertEquals("Alien", list.getList().get(0).getContents());
    }

    @Test
    public void unknownFieldsAreIgnored() throws Exception {
        Settings settings = new Settings();
        ListOfLists lists = new ListOfLists(settings);
        lists.CreateList(Constants.BASIC, "Groceries").addItem(new BaseListItem("Milk"));
        String json = BackupSerializer.toJson(lists, settings, 1, "1.0")
                .replace("\"contents_\": \"Milk\"", "\"contents_\": \"Milk\", \"someNewField\": {\"a\": [1, 2]}");

        BackupSerializer.Backup backup = BackupSerializer.fromJson(json);
        assertEquals("Milk", listAt(backup.lists, 0).getList().get(0).getContents());
    }

    @Test
    public void rejectsBackupsFromANewerFormat() {
        Settings settings = new Settings();
        String json = BackupSerializer.toJson(new ListOfLists(settings), settings, 1, "1.0")
                .replace("\"formatVersion\": " + BackupSerializer.FORMAT_VERSION, "\"formatVersion\": 999");
        try {
            BackupSerializer.fromJson(json);
            fail();
        } catch (BackupSerializer.BackupFormatException e) {
            assertTrue(e.getMessage().contains("newer version"));
            assertEquals(BackupSerializer.BackupFormatException.Reason.TOO_NEW, e.reason);
        }
    }

    @Test
    public void rejectsFilesThatAreNotBackups() {
        for (String bad : new String[]{"", "not json", "[]", "{\"lists\": {}}", "{\"format\": \"ListsApp backup\", \"formatVersion\": 1}"}) {
            try {
                BackupSerializer.fromJson(bad);
                fail("accepted: " + bad);
            } catch (BackupSerializer.BackupFormatException expected) {
                assertFalse(expected.getMessage().isEmpty());
                assertNotNull(expected.reason);
            }
        }
    }

    @Test
    public void emptyDataRoundTrips() throws Exception {
        Settings settings = new Settings();
        BackupSerializer.Backup backup = BackupSerializer.fromJson(
                BackupSerializer.toJson(new ListOfLists(settings), settings, 1, "1.0"));
        assertEquals(0, backup.listCount());
        assertTrue(backup.lists.getCurrentList() instanceof BasicList);
        assertEquals(new ArrayList<String>(), backup.settings.getUserTages().getList());
    }

    private static String stripCreatedAt(String json) {
        return json.replaceAll("\"createdAt\": \"[^\"]*\"", "");
    }
}
