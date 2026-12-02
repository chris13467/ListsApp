package com.Monsoon.lists.enums;

import android.content.Context;

import androidx.annotation.StringRes;

import com.Monsoon.lists.R;
import com.Monsoon.lists.util.Constants;

import java.io.Serializable;

public enum Frequency implements Serializable {
    ONCE(Constants.ONCE_V, R.string.frequency_once),
    DAILY(Constants.DAILY_V, R.string.frequency_daily),
    EVERY_OTHER_DAY(Constants.EVERY_OTHER_DAY_V, R.string.frequency_every_other_day),
    WEEKLY(Constants.WEEKLY_V, R.string.frequency_weekly),
    BI_WEEKLY(Constants.BI_WEEKLY_V, R.string.frequency_bi_weekly),
    MONTHLY(Constants.MONTHLY_V, R.string.frequency_monthly),
    BI_MONTHLY(Constants.BI_MONTHLY_V, R.string.frequency_bi_monthly),
    ANNUALLY(Constants.ANNUALLY_V, R.string.frequency_annually);

    /** The frequencies offered in the frequency drop down, in order, after its "required" prompt. */
    private static final Frequency[] SPINNER_OPTIONS = {ONCE, DAILY, WEEKLY, BI_WEEKLY, MONTHLY, ANNUALLY};

    public final int index;
    @StringRes
    public final int label;

    private Frequency(int days, @StringRes int label){
        this.index = days;
        this.label = label;
    }

    public String getLabel(Context context){
        return context.getString(label);
    }

    /** Labels for the frequency drop down: the "required" prompt, then each option. */
    public static String[] getLabels(Context context){
        String[] labels = new String[SPINNER_OPTIONS.length + 1];
        labels[0] = context.getString(R.string.frequency_required);
        for (int i = 0; i < SPINNER_OPTIONS.length; i++){
            labels[i + 1] = SPINNER_OPTIONS[i].getLabel(context);
        }
        return labels;
    }

    /** The frequency at a position of the drop down built from getLabels(). */
    public static Frequency getFrequencyBySpinnerPosition(int position){
        if (position < 1 || position > SPINNER_OPTIONS.length) return ONCE;
        return SPINNER_OPTIONS[position - 1];
    }

    /** The drop down position of this frequency, or 0 (the prompt) if it isn't offered there. */
    public int getSpinnerPosition(){
        for (int i = 0; i < SPINNER_OPTIONS.length; i++){
            if (SPINNER_OPTIONS[i] == this) return i + 1;
        }
        return 0;
    }
}
