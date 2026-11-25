package com.Monsoon.lists.fragments.ExpenseFragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Monsoon.lists.Adapters.ExpenseAdapters.BudgetListAdapter;
import com.Monsoon.lists.Adapters.ExpenseAdapters.ExpenseListAdapter;
import com.Monsoon.lists.ListItems.ExpenseItems.ChargeItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.Expense.BudgetList;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.FragmentBudgetBinding;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;

import java.time.LocalDate;
import java.util.Locale;

public class BudgetFragment extends AbstractListFragment<FragmentBudgetBinding, ExpenseList, ExpenseItem, ExpenseListAdapter.ViewHolder> {

    private BudgetListAdapter bAdapter;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
      binding = FragmentBudgetBinding.inflate(inflater, container, false);
      return binding.getRoot();
    }

    @Override
    protected void onChildViewCreated() {
        // Todo: change frequency to be not hardcoded
//        BudgetList budgetList = new BudgetList(list, Frequency.BI_WEEKLY, LocalDate.now());
//        binding.incomeTotal.setText(String.format(Locale.US,"Total Income: $%.2f", budgetList.getTotalIncome()));
//        binding.expenseTotal.setText(String.format(Locale.US, "Total Expenses: $%.1f", budgetList.getTotalExpenses()));
//        binding.budgetDifference.setText(String.format(Locale.US, "Budget Difference: $%.1f", budgetList.getBudgetDifference()));
//        if (budgetList.getBudgetDifference() > 0 && budgetList.getNextPeriodAmount() < 0){
//            binding.amountNeededForNextPeriod.setText(String.format(Locale.US, "Next period Under amount: $%.1f", budgetList.getNextPeriodAmount()));
//            binding.leftOverFunds.setText(String.format(Locale.US, "Amount Left over funds: $%.1f", budgetList.getLeftOverFunds()));
//        }
//        binding.budgetListView.setLayoutManager(new LinearLayoutManager(requireContext()));
//        bAdapter = new BudgetListAdapter(budgetList, new onListItemClickedListener<ChargeItem>() {
//            @Override
//            public void onItemClick(ChargeItem item) {
//                onListItemClicked();
//            }
//
//            @Override
//            public void onItemLongClick(ChargeItem item) {
//
//            }
//
//            @Override
//            public void onItemSelected(ChargeItem item) {
//
//            }
//        });
//        binding.budgetListView.setAdapter(bAdapter);
    }

    @Override
    protected void OnDropClearView() {    }

    @Override
    protected boolean ErrorCheckInputs() {
        //todo
        return true;
    }

    @Override
    protected void onError() {
        super.onError();
        Animation shakeAnim = AnimationUtils.loadAnimation(getContext(), R.anim.shake);
        requireView().startAnimation(shakeAnim);
        //todo
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    @Override
    public void AddNewListItem() {
        //todo
    }

    @Override
    protected void SetupRequiredVars() {
        //ADD = MenuState.BOOK_LIST_ADD;
       // EDIT = MenuState.BOOK_LIST_EDIT;
        NORMAL = MenuState.BUDGET_NORMAL;
       // SELECT_MODE = MenuState.BOOK_LIST_SELECT_MODE;
        parent = R.id.action_return_to_expense_main;

    }

    @Override
    protected void resetInputs() {

    }

    @Override
    protected void loadEditItemOnAddPane() {

    }

}