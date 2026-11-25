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
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeItem;
import com.Monsoon.lists.ListItems.ExpenseItems.CreditItem;
import com.Monsoon.lists.ListItems.ExpenseItems.DebtItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.Expense.BudgetList;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Util;

import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class BudgetListAdapter extends AbstractListAdapter<BudgetList, ChargeItem, BudgetListAdapter.ViewHolder> {



    public class ViewHolder extends ListsViewHolder<ChargeItem> {


        public ViewHolder(View itemView){
            super(itemView);

        }

        @Override
        public void bind(ChargeItem item, onListItemClickedListener<ChargeItem> listener) {
           setUniversalViewBinding(item, listener, isSelectMode);

        }


    }


    public BudgetListAdapter(BudgetList data, onListItemClickedListener<ChargeItem> listener){
        super(data, listener);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        BudgetListAdapter.ViewHolder viewHolder = null;
        Log.d(TAG, "Rv_active_Child.." + viewType);

        viewHolder = new BudgetListAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).
                inflate(R.layout.expense_list_item, parent, false));
        return viewHolder;
    }

    @Override
    protected ChargeItem getCurrentItem(int position) {
            return (ChargeItem) data.getList().get(position);
    }


    @Override
    public int getItemCount() {
        return data.getList().size();
    }

}
