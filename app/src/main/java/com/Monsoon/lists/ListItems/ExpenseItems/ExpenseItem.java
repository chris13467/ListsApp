package com.Monsoon.lists.ListItems.ExpenseItems;


import android.util.Log;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class ExpenseItem extends BaseListItem {
    public enum ExpenseType{
        Income,
        Bill,
        Dept,
        Credit
    }
    private static final long serialVersionUID = 1L;



    protected String Company;

    protected ExpenseType expenseType;
    protected ArrayList<ChargeHistoryItem> changeLog;
    protected int currentChangeLogIndex;
    protected ArrayList<ChargeItem> Charges;
    protected int currentChargesIndex;



    public ExpenseItem(String ExpenseName, ExpenseType type, double charge_amount, Frequency frequency, LocalDate StartDate){
        super(ExpenseName);
        changeLog = new ArrayList<>();
        this.expenseType = type;
        ChargeHistoryItem HistoryStart = new ChargeHistoryItem(charge_amount, StartDate, frequency);
        changeLog.add(HistoryStart);
        currentChangeLogIndex = 0;
        fillChargeLogToDate(LocalDate.now());
        Log.d("Debug", "ExpenseItem: Charges size: " + String.valueOf(Charges.size()));
        Log.d("Debug", "ExpenseItem: current Charge: " + String.valueOf(currentChargesIndex));
    }

    public ExpenseItem(String ExpenseName, ExpenseType type, double charge_amount, Frequency frequency, LocalDate StartDate, LocalDate EndDete) {
        super(ExpenseName);
        changeLog = new ArrayList<>();
        this.expenseType = type;
        ChargeHistoryItem HistoryStart = new ChargeHistoryItem(charge_amount, StartDate, EndDete, frequency);
        changeLog.add(HistoryStart);
        currentChangeLogIndex = 0;
        fillChargeLogToDate(LocalDate.now());
    }

    public boolean AddNextCharge(){
        if (Charges.isEmpty()) return false;
        ChargeItem lastItem = Charges.get(Charges.size() - 1);
        LocalDate nextChargeDate = Util.getNextDate(lastItem.chargeDate, getCurrentChargeInfo().getFrequency());
        ChargeHistoryItem curInfo = getChargeInfoByDate(nextChargeDate);

        if (curInfo == null) return false;
        ChargeItem nextCharge = new ChargeItem(curInfo.getCurrentBudgetedAmount(), nextChargeDate);
        if (getEndDate() != null && nextChargeDate.isAfter(getEndDate())) return false;
        Charges.add(nextCharge);
        return true;

    }

    public void AddChange(ChargeHistoryItem newHistory){
        //TODO:
    }

    public boolean checkIndexInvalid(int index){
        if (index < 0) return true;
        if (index >= Charges.size()){
            return !AddNextCharge();
        }
        return false;
    }



    private void fillChargeLogToDate(LocalDate date){
        LocalDate currentDate;
        if (Charges == null){
            Charges = new ArrayList<>();
            currentDate = getStartDate();
            date = Util.getNextDate(date, getCurrentChargeInfo().getFrequency());
        } else {
            currentDate = Util.getNextDate(Charges.get(Charges.size() - 1).getChargeDate(), getCurrentChargeInfo().getFrequency());
        }

        while (!currentDate.isAfter(date) && (getEndDate() == null || !currentDate.isAfter(getEndDate()))){
            ChargeHistoryItem currentChargeInfo = getChargeInfoByDate(currentDate);
            if (currentChargeInfo != null){
                ChargeItem currentCharge = new ChargeItem(currentChargeInfo.getCurrentBudgetedAmount(), currentDate);
                Charges.add(currentCharge);
               currentDate = Util.getNextDate(currentDate, currentChargeInfo.getFrequency());
            } else break;

        }
        // An item that starts after the fill date (e.g. a future start date) would
        // otherwise have no charges at all. Always keep its first charge so the
        // list is never empty.
        if (Charges.isEmpty()){
            ChargeHistoryItem firstChargeInfo = getChargeInfoByDate(getStartDate());
            if (firstChargeInfo != null){
                Charges.add(new ChargeItem(firstChargeInfo.getCurrentBudgetedAmount(), getStartDate()));
            }
        }
        findCurrentChargeIndex();
    }

    private ChargeHistoryItem getChargeInfoByDate(LocalDate date){

        for (ChargeHistoryItem chargeInfo : changeLog){
            if (!date.isBefore(chargeInfo.getStartDate())
                    && (chargeInfo.getEndDate() == null || !date.isAfter(chargeInfo.getEndDate()))){
                return chargeInfo;
            }
        }
        return null;
    }



    private void findCurrentChargeIndex(){
        if (Charges.isEmpty()){
            currentChargesIndex = -1;
            return;
        }
        currentChargesIndex = 0;
        // stop at the last charge so an item that has ended doesn't run off the list
        while (currentChargesIndex < Charges.size() - 1
                && Util.getNextDate(getCurrentCharge().chargeDate, getCurrentChargeInfo().getFrequency())
                .isBefore(LocalDate.now())) currentChargesIndex++;
    }
    public String getCompany() {
        return Company;
    }

    public void setCompany(String company) {
        Company = company;
    }

    public ExpenseType getExpenseType() {
        return expenseType;
    }

    public void setExpenseType(ExpenseType expenseType) {
        this.expenseType = expenseType;
    }

    public ArrayList<ChargeHistoryItem> getChangeLog() {
        return changeLog;
    }

    public ArrayList<ChargeItem> getCharges() {
        return Charges;
    }

    public ChargeHistoryItem getCurrentChargeInfo(){
        return changeLog.get(currentChangeLogIndex);
    }

    public ChargeItem getCurrentCharge(){
        if (currentChargesIndex >= 0){
            return Charges.get(currentChargesIndex);
        }
        return null;
    }

    public LocalDate getStartDate(){
        return changeLog.get(0).getStartDate();
    }

    public LocalDate getEndDate(){
        return changeLog.get(changeLog.size() - 1).getEndDate();
    }

    public ArrayList<ChargeItem> getChargesWithinDates(LocalDate start, LocalDate end){
        ArrayList<ChargeItem> list = new ArrayList<>();
        fillChargeLogToDate(end);
        for (ChargeItem charge : Charges){
            if (!charge.chargeDate.isBefore(start) && charge.chargeDate.isBefore(end)){
                list.add(charge);
            }
        }
        return list;
    }

    public int getCurrentChargesIndex() {
        return currentChargesIndex;
    }
}

