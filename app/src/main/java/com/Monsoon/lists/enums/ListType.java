package com.Monsoon.lists.enums;

import androidx.annotation.ColorRes;

import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.R;

import java.io.Serializable;

public enum ListType implements Serializable {
    NUMBERED_LIST(Constants.NUMBERED, R.color.numbered_list),
    BOOK_LIST(Constants.BOOK, R.color.book_list),
    BOOK_SERIES_LIST(Constants.BOOK_SERIES, R.color.book_series_list),
    EXPENSE_LIST(Constants.EXPENSE_LIST, R.color.expense_list);

    public final String label;
    public final int color;

    private ListType(String label, @ColorRes int color){
        this.label = label;
        this.color = color;
    }
}
