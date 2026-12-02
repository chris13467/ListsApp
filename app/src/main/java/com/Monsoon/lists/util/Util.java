package com.Monsoon.lists.util;

import android.content.Context;

import com.Monsoon.lists.R;
import com.Monsoon.lists.enums.Frequency;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Util {

    public static String getTagsString(Context context, Tags tags, boolean addTag){
        StringBuilder sb = new StringBuilder(context.getString(R.string.tags_prefix));
        for (int i = 0; i < tags.getList().size(); i++){
            sb.append(tags.getList().get(i));
            if (i < tags.getList().size() - 1) sb.append(", ");
        }
        if (addTag){
            sb.append("   ");
            sb.append(context.getString(R.string.add_new_tag));
        }

        return sb.toString();
    }

    public static String getOrdinal(Context context, int num) {
        if (num <= 0) return String.valueOf(num);

        // Handle the 11th, 12th, and 13th exceptions
        if (num % 100 >= 11 && num % 100 <= 13) {
            return context.getString(R.string.ordinal_th, num);
        }

        switch (num % 10) {
            case 1:  return context.getString(R.string.ordinal_st, num);
            case 2:  return context.getString(R.string.ordinal_nd, num);
            case 3:  return context.getString(R.string.ordinal_rd, num);
            default: return context.getString(R.string.ordinal_th, num);
        }
    }

    public static String getDateString(LocalDate date){
        return date.format(DateTimeFormatter.ofPattern(Constants.DATE_FORMAT));
    }

    public static LocalDate getNextDate(LocalDate startDate, Frequency frequency){
        LocalDate resultingDate;
        switch (frequency){
            case DAILY:
                resultingDate = startDate.plusDays(1);
                break;
            case WEEKLY:
                resultingDate = startDate.plusDays(7);
                break;
            case BI_WEEKLY:
                resultingDate = startDate.plusDays(14);
                break;
            case MONTHLY:
                resultingDate = startDate.plusMonths(1);
                break;
            case ANNUALLY:
                resultingDate = startDate.plusYears(1);
                break;
            default:
                resultingDate = LocalDate.now().plusDays(1);
        }
        return resultingDate;
    }
}
