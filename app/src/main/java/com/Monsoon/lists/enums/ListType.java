package com.Monsoon.lists.enums;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.R;

import java.io.Serializable;

public enum ListType implements Serializable {
    NUMBERED_LIST(Constants.NUMBERED, R.string.list_type_numbered, R.color.numbered_list),
    BOOK_LIST(Constants.BOOK, R.string.list_type_book, R.color.book_list),
    BOOK_SERIES_LIST(Constants.BOOK_SERIES, R.string.list_type_book_series, R.color.book_series_list),
    EXPENSE_LIST(Constants.EXPENSE_LIST, R.string.list_type_expense, R.color.expense_list);

    /** The type key saved with each list. Not shown to the user and not translated. */
    public final String label;
    /** The name shown to the user, and the default name of a new list of this type. */
    @StringRes
    public final int displayName;
    public final int color;

    private ListType(String label, @StringRes int displayName, @ColorRes int color){
        this.label = label;
        this.displayName = displayName;
        this.color = color;
    }
}
