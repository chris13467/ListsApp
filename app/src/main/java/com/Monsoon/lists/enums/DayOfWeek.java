package com.Monsoon.lists.enums;

import androidx.annotation.StringRes;

import com.Monsoon.lists.R;
import com.Monsoon.lists.util.Constants;

import java.io.Serializable;
import java.time.LocalDate;

public enum DayOfWeek implements Serializable {
    SUNDAY(Constants.SUNDAY_V, R.string.day_sunday),
    MONDAY(Constants.MONDAY_V, R.string.day_monday),
    TUESDAY(Constants.TUESDAY_V, R.string.day_tuesday),
    WEDNESDAY(Constants.WEDNESDAY_V, R.string.day_wednesday),
    THURSDAY(Constants.THURSDAY_V, R.string.day_thursday),
    FRIDAY(Constants.FRIDAY_V, R.string.day_friday),
    SATURDAY(Constants.SATURDAY_V, R.string.day_saturday);

    public final int index;
    @StringRes
    public final int label;

    private DayOfWeek(int index, @StringRes int label){
        this.label = label;
        this.index = index;
    }

    public static DayOfWeek getDayByIndex(int index){
        switch (index){
            case 0:
                return DayOfWeek.SUNDAY;
            case 1:
                return DayOfWeek.MONDAY;
            case 2:
                return DayOfWeek.TUESDAY;
            case 3:
                return DayOfWeek.WEDNESDAY;
            case 4:
                return DayOfWeek.THURSDAY;
            case 5:
                return DayOfWeek.FRIDAY;
            default:
                return DayOfWeek.SATURDAY;
        }
    }

    public static DayOfWeek getDayOfWeekFromDate(LocalDate date){
        return DayOfWeek.getDayByIndex(date.getDayOfWeek().getValue() % Constants.DAYS_PER_WEEK);
    }
}
