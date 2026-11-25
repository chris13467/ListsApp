package com.Monsoon.lists.ListItems.ExpenseItems;


import com.Monsoon.lists.enums.Frequency;

import java.time.LocalDate;

public class CreditItem extends DebtItem {
    private static final long serialVersionUID = 1L;
    private double CreditLimit;

    public CreditItem(String ExpenseName, double charge_amount, Frequency frequency,
                      double principle, double interestRate, double CreditLimit,
                      LocalDate StartDate){
        super(ExpenseName, charge_amount, frequency,principle, interestRate, StartDate);
        this.CreditLimit = CreditLimit;
        this.expenseType = ExpenseType.Credit;
    }
    public CreditItem(String ExpenseName, double charge_amount, Frequency frequency,
                      double principle, double interestRate, double CreditLimit,
                      LocalDate StartDate, LocalDate EndDate){
        super(ExpenseName, charge_amount, frequency,principle, interestRate, StartDate, EndDate);
        this.CreditLimit = CreditLimit;
        this.expenseType = ExpenseType.Credit;
    }

    public double getCreditLimit() {
        return CreditLimit;
    }

    public void setCreditLimit(double creditLimit) {
        CreditLimit = creditLimit;
    }
}

