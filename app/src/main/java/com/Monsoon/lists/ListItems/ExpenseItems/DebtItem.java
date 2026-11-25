package com.Monsoon.lists.ListItems.ExpenseItems;


import com.Monsoon.lists.enums.Frequency;

import java.time.LocalDate;

public class DebtItem extends ExpenseItem {
    private static final long serialVersionUID = 1L;
    protected double principle;
    protected double interestRate;

    public DebtItem(String ExpenseName, double charge_amount, Frequency frequency,
                    double principle, double interestRate, LocalDate StartDate){
        super(ExpenseName, ExpenseType.Dept, charge_amount, frequency, StartDate);
        this.principle = principle;
        this.interestRate = interestRate;
    }
    public DebtItem(String ExpenseName, double charge_amount, Frequency frequency,
                    double principle, double interestRate, LocalDate StartDate, LocalDate EndDate){
        super(ExpenseName, ExpenseType.Dept, charge_amount, frequency, StartDate, EndDate);
        this.principle = principle;
        this.interestRate = interestRate;
    }

    public double getPrinciple() {
        return principle;
    }

    public void setPrinciple(double principle) {
        this.principle = principle;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }
}

