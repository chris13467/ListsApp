package com.Monsoon.lists.Adapters.ExpenseAdapters;

import static android.content.ContentValues.TAG;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.Monsoon.lists.Adapters.ParentAdapters.AbstractListAdapter;
import com.Monsoon.lists.Adapters.ParentAdapters.ListsViewHolder;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeHistoryItem;
import com.Monsoon.lists.ListItems.ExpenseItems.CreditItem;
import com.Monsoon.lists.ListItems.ExpenseItems.DebtItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Util;

import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class ExpenseListAdapter extends AbstractListAdapter<ExpenseList, ExpenseItem, ExpenseListAdapter.ViewHolder> {

    TextView companyView, dateInfoView, endDateView, paymentInfoView, principleView,
    creditLimitView;


    public class ViewHolder extends ListsViewHolder<ExpenseItem> {


        public ViewHolder(View itemView){
            super(itemView);
            textContent = itemView.findViewById(R.id.expense_item_name);
            companyView = itemView.findViewById(R.id.expense_item_company);
            dateInfoView = itemView.findViewById(R.id.expense_item_date_info);
            endDateView = itemView.findViewById(R.id.expense_item_end_date);
            paymentInfoView = itemView.findViewById(R.id.expense_item_payment_info);
            principleView = itemView.findViewById(R.id.expense_item_principle);
            creditLimitView = itemView.findViewById(R.id.expense_item_credit_limit);
        }

        @Override
        public void bind(ExpenseItem item, onListItemClickedListener<ExpenseItem> listener) {
           setUniversalViewBinding(item, listener, isSelectMode);
           textContent.setText(item.getContents());
           companyView.setText(item.getCompany());
           dateInfoView.setText(getDateInfoString(item));
           if (item.getEndDate() != null){
               endDateView.setVisibility(View.VISIBLE);
               endDateView.setText(getEndDateString(item));
           }
           paymentInfoView.setText(getPaymentInfoString(item));
           if (item instanceof DebtItem){
               principleView.setVisibility(View.VISIBLE);
               principleView.setText(getPrincipleString((DebtItem) item));
           }
           if (item instanceof CreditItem){
               creditLimitView.setVisibility(View.VISIBLE);
               creditLimitView.setText(getCreditLimitString((CreditItem) item));
           }

        }

        private String formatString(int resId, Object... args){
            return String.format(Locale.US, itemView.getContext().getString(resId), args);
        }

        private String getChargeType(ExpenseItem item){
            if (item.getExpenseType() == ExpenseItem.ExpenseType.Income)
                return itemView.getContext().getString(R.string.expense_type_income);
            else return itemView.getContext().getString(R.string.expense_type_charge);
        }

        private String getEndDateString(ExpenseItem item){
            return formatString(R.string.expense_end_date, Util.getDateString(item.getEndDate()));
        }

        private String getPaymentInfoString(ExpenseItem item){
            ChargeHistoryItem currentChargeInfo = item.getCurrentChargeInfo();
            if (currentChargeInfo.getCurrentMinimumChargeAmount() == currentChargeInfo.getCurrentBudgetedAmount()){
                return formatString(R.string.expense_amount, getChargeType(item),
                        currentChargeInfo.getCurrentBudgetedAmount());
            } else {
                return formatString(R.string.expense_minimum_and_budgeted, getChargeType(item),
                        currentChargeInfo.getCurrentMinimumChargeAmount(),
                        currentChargeInfo.getCurrentBudgetedAmount());
            }
        }

        private String getPrincipleString(DebtItem item){
            return formatString(R.string.expense_principle_and_interest,
                    item.getPrinciple(), item.getInterestRate());
        }

        private String getCreditLimitString(CreditItem item){
            return formatString(R.string.expense_credit_limit, item.getCreditLimit());
        }

        private String getDateInfoString(ExpenseItem item){
            ChargeHistoryItem currentChargeInfo = item.getCurrentChargeInfo();
            Frequency frequency = currentChargeInfo.getFrequency();
            String chargeType = getChargeType(item);
            String frequencyText = formatString(R.string.expense_frequency, chargeType,
                    frequency.getLabel(itemView.getContext()));
            String dateText;
            switch (frequency){
                case ONCE:
                    dateText = formatString(R.string.expense_date, chargeType,
                            Util.getDateString(currentChargeInfo.getStartDate()));
                    break;
                case WEEKLY:
                    dateText = formatString(R.string.expense_day, chargeType,
                            currentChargeInfo.getStartDate().getDayOfWeek()
                                    .getDisplayName(TextStyle.FULL, Locale.US));
                    break;
                case MONTHLY:
                    dateText = formatString(R.string.expense_date, chargeType,
                            Util.getOrdinal(itemView.getContext(),
                                    currentChargeInfo.getStartDate().getDayOfMonth()));
                    break;
                case ANNUALLY:
                    dateText = formatString(R.string.expense_date, chargeType,
                            currentChargeInfo.getStartDate()
                                    .format(DateTimeFormatter.ofPattern(Constants.MONTH_DAY_FORMAT)));
                    break;
                case BI_WEEKLY:
                    dateText = formatString(R.string.expense_day_every_other, chargeType,
                            currentChargeInfo.getStartDate().getDayOfWeek()
                                    .getDisplayName(TextStyle.FULL, Locale.US));
                    break;
                default:
                    return frequencyText;
            }
            return formatString(R.string.expense_frequency_and_date, frequencyText, dateText);
        }


    }


    public ExpenseListAdapter(ExpenseList data, onListItemClickedListener<ExpenseItem> listener){
        super(data, listener);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ExpenseListAdapter.ViewHolder viewHolder = null;
        Log.d(TAG, "Rv_active_Child.." + viewType);

        viewHolder = new ExpenseListAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).
                inflate(R.layout.expense_list_item, parent, false));
        return viewHolder;
    }

    @Override
    protected ExpenseItem getCurrentItem(int position) {
            return (ExpenseItem) data.getList().get(position);
    }


    @Override
    public int getItemCount() {
        return data.getList().size();
    }

}
