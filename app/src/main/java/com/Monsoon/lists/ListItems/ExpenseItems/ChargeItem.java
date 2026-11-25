package com.Monsoon.lists.ListItems.ExpenseItems;

import com.Monsoon.lists.ListItems.BaseListItem;

import java.time.LocalDate;

public class ChargeItem extends BaseListItem {
    private static final long serialVersionUID = 1L;
    protected double charge_amount_expected;
    protected double charge_amount_actual;
    protected LocalDate chargeDate;

    public ChargeItem(double charge_amount, LocalDate chargeDate){
        super();
        this.charge_amount_expected = charge_amount;
        this.charge_amount_actual = 0;
        this.chargeDate = chargeDate;
    }

    public void setCharge_amount_actual(double actual){
        this.charge_amount_actual = actual;
    }

    public double getCharge_amount_actual(){
        return this.charge_amount_actual;
    }

    public double getCharge_amount_expected(){
        return this.charge_amount_expected;
    }

    public LocalDate getChargeDate(){
        return this.chargeDate;
    }




}
