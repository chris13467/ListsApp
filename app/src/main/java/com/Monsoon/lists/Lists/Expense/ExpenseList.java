package com.Monsoon.lists.Lists.Expense;

import android.icu.util.LocaleData;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeHistoryItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.util.Constants;

import java.time.LocalDate;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Locale;

public class ExpenseList extends baseList {
    public enum ListMode{
        INCOME,
        BILLS,
        DEBTS;
    }
    // Income
    // existing items_
    // Bills
    private ArrayList<BaseListItem> bills;
    // Depts
    private ArrayList<BaseListItem> debts;
    private ListMode listMode;

    private static final long serialVersionUID = 1L;
    public ExpenseList(){
        super();
        items_ = new ArrayList<>();
        bills = new ArrayList<>();
        debts = new ArrayList<>();
        listType_ = Constants.EXPENSE_LIST;
    }

    public ExpenseList(String name){
        super(name);
        items_ = new ArrayList<>();
        bills = new ArrayList<>();
        debts = new ArrayList<>();
        listType_ = Constants.EXPENSE_LIST;
    }

    public LocalDate getRangeStartDate(LocalDate target, Frequency range){
        ExpenseItem item = null;
        if (!items_.isEmpty()){
           item = findLastExpense(items_, range);
        } else if (!bills.isEmpty()) {
            item = findLastExpense(bills, range);
        } else if (!debts.isEmpty()){
            item = findLastExpense(debts, range);
        } else return null;
        return findExpenseLastCharge(item, target, range);
    }

    public void setListMode(ListMode listMode){
        this.listMode = listMode;
    }

    public ListMode getListMode(){
        return this.listMode;
    }


    @Override
    public AbstractList<BaseListItem> getList() {
        if (listMode != null){
            switch (listMode){
                case INCOME:
                    return super.getList();
                case BILLS:
                    return bills;
                case DEBTS:
                    return debts;
            }
        }
        return super.getList();

    }

    @Override
    public BaseListItem getSelected() {
        switch (listMode){
            case INCOME:
                return super.getSelected();
            case BILLS:
                for (BaseListItem i : bills){
                    if (i.isSelected()) {
                        return i;
                    }
                }
                return new BaseListItem();
            case DEBTS:
                for (BaseListItem i : debts){
                    if (i.isSelected()) {
                        return i;
                    }
                }
                return new BaseListItem();
            default:
                return new BaseListItem();
        }

    }

    @Override
    public void clearSelections() {
        switch (listMode){
            case INCOME:
                super.clearSelections();
                break;
            case BILLS:
                for (BaseListItem i : bills){
                    i.setSelected(false);
                }
                break;
            case DEBTS:
                for (BaseListItem i : debts){
                    i.setSelected(false);
                }
                break;
            default:
        }

    }

    @Override
    public void addItem(BaseListItem item) {
        switch (listMode){
            case INCOME:
                super.addItem(item);
                break;
            case BILLS:
                bills.add(item);
                break;
            case DEBTS:
                debts.add(item);
                break;
            default:

        }

    }

    @Override
    public boolean removeItem(BaseListItem item) {
        switch (listMode){
            case INCOME:
                return super.removeItem(item);
            case BILLS:
                return bills.remove(item);
            case DEBTS:
                return debts.remove(item);
            default:
                return false;
        }

    }

    @Override
    public boolean removeItem(String contents) {
        int index = -1;
        boolean found = false;
        switch (listMode){
            case INCOME:
                return super.removeItem(contents);
            case BILLS:
                for (int i = 0; i < bills.size(); i++){
                    if (bills.get(i).getContents().equals(contents)){
                        index = i;
                        found = true;
                        break;
                    }
                }
                bills.remove(index);
                return found;
            case DEBTS:
                for (int i = 0; i < debts.size(); i++){
                    if (debts.get(i).getContents().equals(contents)){
                        index = i;
                        found = true;
                        break;
                    }
                }
                debts.remove(index);
                return found;
            default:
                return false;
        }

    }

    @Override
    public boolean removeItem(int position) {

        switch (listMode){
            case INCOME:
                return super.removeItem(position);
            case BILLS:
                if (position >= bills.size() || position < 0) return false;
                bills.remove(position);
                return true;
            case DEBTS:
                if (position >= debts.size() || position < 0) return false;
                debts.remove(position);
                return true;
            default:
                return false;
        }
    }

    @Override
    public int getNumSelected() {
        int count = 0;
        switch (listMode){
            case INCOME:
                return super.getNumSelected();
            case BILLS:
                for (BaseListItem i : bills){
                    if (i.isSelected()) count++;
                }
                return count;
            case DEBTS:
                for (BaseListItem i : debts){
                    if (i.isSelected()) count++;
                }
                return count;
            default:
                return 0;
        }

    }

    @Override
    public void deleteSelected() {
        switch (listMode){
            case INCOME:
                super.deleteSelected();
                break;
            case BILLS:
                for (int i = bills.size() - 1; i >= 0; i--){
                    if (bills.get(i).isSelected()) removeItem(i);
                }
                break;
            case DEBTS:
                for (int i = debts.size() - 1; i >= 0; i--){
                    if (debts.get(i).isSelected()) removeItem(i);
                }
                break;
            default:

        }
    }

    private LocalDate findExpenseLastCharge(ExpenseItem item, LocalDate target, Frequency range){
        ChargeItem currentCharge = null;
        int numDaysBack = 0;
        int index = item.getCurrentChargesIndex();
        if (index < 0 || index >= item.getCharges().size()) return null;
        switch (range){
            case DAILY:
                numDaysBack = 1;
                break;
            case WEEKLY:
                numDaysBack = 7;
                break;
            case BI_WEEKLY:
                numDaysBack = 14;
                break;
            case MONTHLY:
                numDaysBack = LocalDate.now().minusMonths(1).lengthOfMonth();
                break;
            case ANNUALLY:
                numDaysBack = LocalDate.now().minusYears(1).lengthOfYear();
                break;
        }

        boolean movedForward = false;
        while (true){
            ChargeItem cur = item.getCharges().get(index);
            // if current charge date not after target
            if (!cur.getChargeDate().isAfter(target)){
                // if current charge date after target - numDaysback return current charge
                if (cur.getChargeDate().isAfter(target.minusDays(numDaysBack))){
                    return cur.getChargeDate();
                }
                // else move index forward and check validity
                movedForward = true;
                if (item.checkIndexInvalid(++index)) return null;
            }
            // charge is after target. If we just stepped forward past the window,
            // no charge falls inside it, so stop instead of bouncing back and forth
            else if (movedForward) return null;
            // else move index back and check validity
            else if (item.checkIndexInvalid(--index)) return null;
        }
    }

    private ExpenseItem findLastExpense(AbstractList<BaseListItem> list, Frequency frequency){
        int minDistance = 100;
        ExpenseItem minDistanceItem = null;
        for (BaseListItem item : list){
            if (item instanceof ExpenseItem){
                int distance = getFrequencyDistance(((ExpenseItem) item).getCurrentChargeInfo(), frequency);
                if (distance < minDistance){
                    minDistance = distance;
                    minDistanceItem = (ExpenseItem) item;
                }
            }
        }
        return minDistanceItem;
    }

    private int getFrequencyDistance(ChargeHistoryItem item, Frequency frequency){
        return Math.abs(item.getFrequency().index - frequency.index);
    }

    public ArrayList<BaseListItem> getBills() {
        return bills;
    }

    public ArrayList<BaseListItem> getDebts() {
        return debts;
    }
}
