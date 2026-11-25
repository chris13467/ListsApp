package com.Monsoon.lists.fragments.ExpenseFragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;

import com.Monsoon.lists.Adapters.ExpenseAdapters.ExpenseListAdapter;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.FragmentExpenseMainBinding;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;

public class ExpenseMainFragment extends AbstractListFragment<FragmentExpenseMainBinding, ExpenseList, ExpenseItem, ExpenseListAdapter.ViewHolder> {


    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
      binding = FragmentExpenseMainBinding.inflate(inflater, container, false);
      return binding.getRoot();
    }

    @Override
    protected void onChildViewCreated() {
        binding.incomeSection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadExpenseList(ExpenseList.ListMode.INCOME);
            }
        });

        binding.billsSection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadExpenseList(ExpenseList.ListMode.BILLS);
            }
        });

        binding.debtsSection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loadExpenseList(ExpenseList.ListMode.DEBTS);
            }
        });

        binding.budgetSection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NavHostFragment.findNavController(ExpenseMainFragment.this).navigate(R.id.action_load_budget_fragment);
            }
        });

        binding.prioritySection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: load to priority Fragment
            }
        });

        binding.payoffSection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // TODO: load to Income Fragment
            }
        });

    }

    @Override
    protected void OnDropClearView() {    }

    @Override
    protected boolean ErrorCheckInputs() {
        return false;
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void AddNewListItem() {
        //not used
    }

    @Override
    protected void SetupRequiredVars() {
        NORMAL = MenuState.EXPENSE_MAIN;
        parent = R.id.action_return_to_lists_of_lists;
    }

    @Override
    protected void resetInputs() {

    }

    @Override
    protected void loadEditItemOnAddPane() {
        // not used
    }

    @Override
    public void OnDeletePressed() {
        // not used
    }

    private void loadExpenseList(ExpenseList.ListMode listMode){
        list.setListMode(listMode);
        NavHostFragment.findNavController(this).navigate(R.id.action_load_expense_list);
    }


}