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

        private String getChargeType(ExpenseItem item){
            if (item.getExpenseType() == ExpenseItem.ExpenseType.Income) return "Income ";
            else return "Charge ";
        }

        private String getEndDateString(ExpenseItem item){
            StringBuilder sb = new StringBuilder("End date: ");
            sb.append(item.getEndDate().format(DateTimeFormatter.ofPattern("MM/dd/yyy")));
            return sb.toString();
        }

        private String getPaymentInfoString(ExpenseItem item){
            StringBuilder sb = new StringBuilder(getChargeType(item));
            ChargeHistoryItem currentChargeInfo = item.getCurrentChargeInfo();
            if (currentChargeInfo.getCurrentMinimumChargeAmount() == currentChargeInfo.getCurrentBudgetedAmount()){
                sb.append(String.format(Locale.US, "amount: $%.2f", currentChargeInfo.getCurrentBudgetedAmount()));
            } else {
                sb.append(String.format(Locale.US,"minimum amount: $%.2f    %sbudgeted amount: $%.2f",
                                currentChargeInfo.getCurrentMinimumChargeAmount(), getChargeType(item)
                        ,currentChargeInfo.getCurrentBudgetedAmount()));
            }
            return sb.toString();
        }

        private String getPrincipleString(DebtItem item){
            return String.format(Locale.US,"Principle: $%.2f    InterestRate: %.2f%%",
                    item.getPrinciple(), item.getInterestRate());
        }

        private String getCreditLimitString(CreditItem item){
            return String.format(Locale.US,"Credit Limit: $%.2f", item.getCreditLimit());
        }

        private String getDateInfoString(ExpenseItem item){
            ChargeHistoryItem currentChargeInfo = item.getCurrentChargeInfo();
            Frequency frequency = currentChargeInfo.getFrequency();
            StringBuilder sb = new StringBuilder(getChargeType(item));
            sb.append("frequency: ");
            sb.append(frequency.label);
            sb.append("    ");
            switch (frequency){
                case ONCE:
                    sb.append(getChargeType(item)).append(" date: ")
                            .append(currentChargeInfo.getStartDate()
                                    .format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
                    break;
                case WEEKLY:
                    sb.append(getChargeType(item)).append(" day: ")
                            .append(currentChargeInfo.getStartDate().getDayOfWeek()
                                    .getDisplayName(TextStyle.FULL, Locale.US));
                    break;
                case MONTHLY:
                    sb.append(getChargeType(item)).append(" date: ")
                            .append(Util.getOrdinal(currentChargeInfo.getStartDate().getDayOfMonth()));
                    break;
                case ANNUALLY:
                    sb.append(getChargeType(item)).append(" date: ")
                            .append(currentChargeInfo.getStartDate()
                                    .format(DateTimeFormatter.ofPattern("MM/dd")));
                    break;
                case BI_WEEKLY:
                    sb.append(getChargeType(item)).append(" day: Every other ")
                            .append(currentChargeInfo.getStartDate().getDayOfWeek()
                                    .getDisplayName(TextStyle.FULL, Locale.US));
                    break;
            }
            return sb.toString();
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
