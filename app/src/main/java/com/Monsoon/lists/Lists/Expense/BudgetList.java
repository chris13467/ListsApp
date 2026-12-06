package com.Monsoon.lists.Lists.Expense;

import android.net.Uri;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.AbstractList;
import java.util.ArrayList;

public class BudgetList extends baseList {
    private double totalIncome, totalExpenses, budgetDifference, nextPeriodAmount, leftOverFunds;
    private LocalDate start, end;

    private static final long serialVersionUID = 1L;
    public BudgetList(ExpenseList expenses, Frequency displayMode, LocalDate target){
        super();
        items_ = new ArrayList<>();
        start = getStartDate(expenses, displayMode, target);
        end = Util.getNextDate(start, displayMode);
        calculateAndAddIncome(expenses);
        calculateAndAddExpenses(expenses);
        calcNextAmount(expenses, displayMode, target);
        calcDiff();
    }

    public BudgetList(ExpenseList expenses, Frequency displayMode, LocalDate target, boolean calcNext){
        super();
        items_ = new ArrayList<>();
        start = getStartDate(expenses, displayMode, target);
        end = Util.getNextDate(start, displayMode);
        calculateAndAddIncome(expenses);
        calculateAndAddExpenses(expenses);
        calcDiff();
    }

    // Use the range start from the expense list. When there isn't one (no charge
    // falls in the range yet), fall back to the Saturday before the target date.
    private static LocalDate getStartDate(ExpenseList expenses, Frequency displayMode, LocalDate target){
        LocalDate rangeStart = expenses.getRangeStartDate(target, displayMode);
        if (rangeStart != null) return rangeStart;
        return target.with(TemporalAdjusters.previous(DayOfWeek.SATURDAY));
    }

    private void calculateAndAddIncome(ExpenseList expenses){
        totalIncome = 0;
        for (BaseListItem item : expenses.getList()){
            if (item instanceof ExpenseItem){
                for (ChargeItem charge : ((ExpenseItem) item).getChargesWithinDates(start, end)){
                    totalIncome += charge.getCharge_amount_expected();
                    items_.add(charge);
                }
            }
        }
    }

    private void calculateAndAddExpenses(ExpenseList expenses){
        totalExpenses = 0;
        for (BaseListItem item : expenses.getBills()){
            if (item instanceof ExpenseItem){
                for (ChargeItem charge : ((ExpenseItem) item).getChargesWithinDates(start, end)){
                    totalExpenses += charge.getCharge_amount_expected();
                    items_.add(charge);
                }
            }
        }
        for (BaseListItem item : expenses.getDebts()){
            if (item instanceof ExpenseItem){
                for (ChargeItem charge : ((ExpenseItem) item).getChargesWithinDates(start, end)){
                    totalExpenses += charge.getCharge_amount_expected();
                    items_.add(charge);
                }
            }
        }
    }

    private void calcDiff(){
        budgetDifference = totalIncome - totalExpenses;
    }

    private void calcNextAmount(ExpenseList expenses, Frequency displayMode, LocalDate target){
        BudgetList next = new BudgetList(expenses, displayMode, Util.getNextDate(target, displayMode), true);
        nextPeriodAmount = next.getBudgetDifference();
        if (nextPeriodAmount < 0) leftOverFunds = budgetDifference - nextPeriodAmount;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public double getBudgetDifference() {
        return budgetDifference;
    }

    public double getNextPeriodAmount() {
        return nextPeriodAmount;
    }

    public double getLeftOverFunds() {
        return leftOverFunds;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }
}
