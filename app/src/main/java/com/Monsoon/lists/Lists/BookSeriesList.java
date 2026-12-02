package com.Monsoon.lists.Lists;

import android.content.Context;

import com.Monsoon.lists.R;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.BookSeriesItem;

import java.util.ArrayList;
import java.util.Comparator;

public class BookSeriesList extends baseList {
    BookSeriesItem currentItem;
    private static final long serialVersionUID = 1L;

    public BookSeriesList(){
        super();
        items_ = new ArrayList<>();
        listType_ = Constants.BOOK_SERIES;
    }
    public BookSeriesList(String name){
        super(name);
        items_ = new ArrayList<>();
        listType_ = Constants.BOOK_SERIES;
    }

    public BookList getAllUpcomingBooks(Context context){
        BookList upcomingBooks = new BookList();
        for (BaseListItem item : items_){
            if (item instanceof BookSeriesItem){
                for (BaseListItem book : ((BookSeriesItem) item).getUpcomingBooks().getList()){
                    if (book instanceof BookItem){
                        String seriesTitle = ((BookItem) book).getSeriesTitle();
                        int bookNumber = ((BookSeriesItem) item).getBookList().getList().size() + ((BookItem) book).getPosition() + 1;
                        String bookName = book.getContents().isBlank()
                                ? context.getString(R.string.series_book_name, seriesTitle, bookNumber)
                                : context.getString(R.string.series_book_name_with_title, seriesTitle, bookNumber, book.getContents());
                        BookItem newBook = new BookItem(bookName, ((BookSeriesItem) item).getTags());
                        newBook.setReleaseDate(((BookItem) book).getReleaseDate());
                        upcomingBooks.addItem(newBook);
                    }
                }
            }
        }
        upcomingBooks.getList().sort(new Comparator<BaseListItem>() {
            @Override
            public int compare(BaseListItem baseListItem, BaseListItem t1) {
                if (baseListItem instanceof BookItem && t1 instanceof BookItem){
                    return ((BookItem) baseListItem).getReleaseDate().compareTo(((BookItem) t1).getReleaseDate());
                }
                return 0;
            }
        });
        return upcomingBooks;
    }

    public BookList getAllEstimatedUpcomingBooks(Context context){
        BookList upcomingBooks = new BookList();
        for (BaseListItem item : items_){
            if (item instanceof BookSeriesItem){
                if (!((BookSeriesItem) item).hasUpcomingBook() && ((BookSeriesItem) item).getEstimatedNewReleaseDate() != null){
                    String bookName = context.getString(R.string.series_book_name, item.getContents(),
                            ((BookSeriesItem) item).getBookList().getList().size() + 1);
                    BookItem newRelease = new BookItem(bookName, ((BookSeriesItem) item).getTags());
                    newRelease.setUpcoming(true);
                    newRelease.setReleaseDate(((BookSeriesItem) item).getEstimatedNewReleaseDate());
                    upcomingBooks.addItem(newRelease);
                }
            }
        }
        upcomingBooks.getList().sort(new Comparator<BaseListItem>() {
            @Override
            public int compare(BaseListItem baseListItem, BaseListItem t1) {
                if (baseListItem instanceof BookItem && t1 instanceof BookItem){
                    return ((BookItem) baseListItem).getReleaseDate().compareTo(((BookItem) t1).getReleaseDate());
                }
                return 0;
            }
        });
        return upcomingBooks;
    }

    public void setCurrentItem(BookSeriesItem cur){
        this.currentItem = cur;
    }

    public BookSeriesItem getCurrentItem(){
        return currentItem;
    }

}
