package com.Monsoon.lists.util;

import android.widget.EditText;
import android.widget.Spinner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ErrorChecker {
    public static boolean checkValidStringInput(EditText editText){
        return !editText.getText().toString().isBlank();
    }

    public static boolean checkValidDateInput(EditText editText, boolean optional){
        if (!checkValidStringInput(editText)) return optional;
        try{
            LocalDate.parse(editText.getText().toString(), DateTimeFormatter.ofPattern(Constants.DATE_FORMAT));
            return true;
        } catch (Exception e){
            return false;
        }
    }

    public static boolean checkValidSpinnerInput(Spinner spinner){
        return spinner.getSelectedItemPosition() != 0;
    }

    public static boolean checkValidCurrencyInput(EditText editText, boolean optional){
        if (!checkValidStringInput(editText)) return optional;
        try{
            double money = Double.parseDouble(editText.getText().toString());
            return money >= 0;
        } catch (Exception e){
            return false;
        }
    }

    public static boolean checkValidPercentageInput(EditText editText, boolean optional){
        if (!checkValidStringInput(editText)) return optional;
        try{
            double percent = Double.parseDouble(editText.getText().toString());
            return percent >= 0 && percent <= 100;
        } catch (Exception e){
            return false;
        }
    }
}
