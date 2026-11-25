package com.Monsoon.lists.ListItems.ExpenseItems;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.enums.Frequency;

import java.time.LocalDate;

public class ChargeHistoryItem extends BaseListItem {
    private static final long serialVersionUID = 1L;
    double currentMinimumChargeAmount;
    double currentBudgetedAmount;
    protected Frequency frequency;
    protected LocalDate StartDate;
    protected LocalDate EndDate;

    public ChargeHistoryItem(double chargeAmount, LocalDate StartDate, Frequency frequency){
        super();
        this.currentMinimumChargeAmount = chargeAmount;
        this.currentBudgetedAmount = chargeAmount;
        this.frequency = frequency;
        this.StartDate = StartDate;
        this.EndDate = null;
    }
    public ChargeHistoryItem(double chargeAmount, LocalDate StartDate, LocalDate endDate, Frequency frequency){
        super();
        this.currentMinimumChargeAmount = chargeAmount;
        this.currentBudgetedAmount = chargeAmount;
        this.frequency = frequency;
        this.StartDate = StartDate;
        this.EndDate = endDate;
    }

    public double getCurrentMinimumChargeAmount() {
        return currentMinimumChargeAmount;
    }

    public void setCurrentMinimumChargeAmount(double currentMinimumChargeAmount) {
        this.currentMinimumChargeAmount = currentMinimumChargeAmount;
    }

    public double getCurrentBudgetedAmount() {
        return currentBudgetedAmount;
    }

    public void setCurrentBudgetedAmount(double currentBudgededAmount) {
        this.currentBudgetedAmount = currentBudgededAmount;
    }

    public LocalDate getStartDate(){
        return StartDate;
    }

    public void setStartDate(LocalDate startDate){
        this.StartDate = startDate;
    }

    public LocalDate getEndDate(){
        return EndDate;
    }

    public void setEndDate(LocalDate endDate){
        this.EndDate = endDate;
    }

    public Frequency getFrequency(){
        return frequency;
    }

    public void setFrequency(Frequency frequency){
        this.frequency = frequency;
    }

}
