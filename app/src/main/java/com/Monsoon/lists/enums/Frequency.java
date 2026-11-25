package com.Monsoon.lists.enums;

import com.Monsoon.lists.util.Constants;

import java.io.Serializable;

public enum Frequency implements Serializable {
    ONCE(Constants.ONCE_V, Constants.ONCE),
    DAILY(Constants.DAILY_V, Constants.DAILY),
    EVERY_OTHER_DAY(Constants.EVERY_OTHER_DAY_V, Constants.EVERY_OTHER_DAY),
    WEEKLY(Constants.WEEKLY_V, Constants.WEEKLY),
    BI_WEEKLY(Constants.BI_WEEKLY_V, Constants.BI_WEEKLY),
    MONTHLY(Constants.MONTHLY_V, Constants.MONTHLY),
    BI_MONTHLY(Constants.BI_MONTHLY_V, Constants.BI_MONTHLY),
    ANNUALLY(Constants.ANNUALLY_V, Constants.ANNUALLY);

    public final int index;
    public final String label;

    private Frequency(int days, String label){
        this.index = days;
        this.label = label;
    }


    public static String[] getLabels(){
        return new String[]{
                Constants.FREQUENCY_LABEL,
                ONCE.label,
                DAILY.label,
                WEEKLY.label,
                BI_WEEKLY.label,
                MONTHLY.label,
                ANNUALLY.label
        };
    }

    public static Frequency getFrequencyByLabel(String label){
        switch (label){
            case Constants.ONCE:
                return ONCE;
            case Constants.DAILY:
                return DAILY;
            case Constants.WEEKLY:
                return WEEKLY;
            case Constants.BI_WEEKLY:
                return BI_WEEKLY;
            case Constants.MONTHLY:
                return MONTHLY;
            case Constants.ANNUALLY:
                return ANNUALLY;
        }
        return ONCE;
    }
}

