package com.Monsoon.lists.fragments.ExpenseFragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Monsoon.lists.Adapters.ExpenseAdapters.ExpenseListAdapter;
import com.Monsoon.lists.ListItems.ExpenseItems.CreditItem;
import com.Monsoon.lists.ListItems.ExpenseItems.DebtItem;
import com.Monsoon.lists.ListItems.ExpenseItems.ExpenseItem;
import com.Monsoon.lists.Lists.Expense.ExpenseList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.FragmentExpenseListBinding;
import com.Monsoon.lists.enums.Frequency;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.ErrorChecker;
import com.Monsoon.lists.util.Popup.Popups;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ExpenseListFragment extends AbstractListFragment<FragmentExpenseListBinding, ExpenseList, ExpenseItem, ExpenseListAdapter.ViewHolder> {


    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
      binding = FragmentExpenseListBinding.inflate(inflater, container, false);
      return binding.getRoot();
    }

    @Override
    protected void onChildViewCreated() {
        binding.expenseListView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ExpenseListAdapter(list, new onListItemClickedListener<ExpenseItem>() {
            @Override
            public void onItemClick(ExpenseItem item) {
                onListItemClicked();
            }

            @Override
            public void onItemLongClick(ExpenseItem item) {

            }

            @Override
            public void onItemSelected(ExpenseItem item) {

            }
        });
        binding.expenseListView.setAdapter(adapter);

        // expense name
        binding.expenseName.setHint(String.format(Locale.US,"%s name (Required)", getChargeType()));
        binding.expenseCompany.setHint(String.format(Locale.US,"%s company (Required)", getChargeType()));

        binding.startDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mainActivityCallback.getPopupGenerator().showDatePickerDialog(new Popups.PopupCallback() {

                    @Override
                    public void onDateSelected(String date) {
                        binding.startDatePicker.setText(date);
                    }
                });
            }
        });

        binding.endDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mainActivityCallback.getPopupGenerator().showDatePickerDialog(new Popups.PopupCallback() {

                    @Override
                    public void onDateSelected(String date) {
                        binding.endDatePicker.setText(date);
                    }
                });
            }
        });

        String[] frequencyLabels = Frequency.getLabels();
        ArrayAdapter<String> frequencyAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, frequencyLabels);
        frequencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.frequencyDropDown.setAdapter(frequencyAdapter);

        binding.minimumPaymentAmount.setHint(getMinimumPaymentAmountHint());
        if (list.getListMode() == ExpenseList.ListMode.DEBTS){
            binding.budgetedPaymentAmount.setVisibility(View.VISIBLE);
            binding.budgetedPaymentAmount.setHint("Budgeted Payment amount (optional)");
            binding.principleAmount.setVisibility(View.VISIBLE);
            binding.principleAmount.setHint("Principle amount (Required)");
            binding.interestRateAmount.setVisibility(View.VISIBLE);
            binding.interestRateAmount.setHint("Interest rate amount (Required)");
            binding.creditCardLimitAmount.setVisibility(View.VISIBLE);
            binding.creditCardLimitAmount.setHint("Credit limit amount (optional)");
        } else {
            binding.budgetedPaymentAmount.setVisibility(View.GONE);
            binding.principleAmount.setVisibility(View.GONE);
            binding.interestRateAmount.setVisibility(View.GONE);
            binding.creditCardLimitAmount.setVisibility(View.GONE);
        }

    }

    @Override
    protected void OnDropClearView() {    }

    @Override
    protected boolean ErrorCheckInputs() {
        StringBuilder sb = new StringBuilder();
        boolean result = true;
        resetAllViewColors();
        if (!ErrorChecker.checkValidStringInput(binding.expenseName)){
            setViewRed(binding.expenseName);
            sb.append(getChargeType()).append(" must have a name.\n");
            result = false;
        }
        if (!ErrorChecker.checkValidStringInput(binding.expenseCompany)){
            setViewRed(binding.expenseCompany);
            sb.append(getChargeType()).append(" must have a company name.\n");
            result = false;
        }
        if (!ErrorChecker.checkValidDateInput(binding.startDatePicker, false)){
            setViewRed(binding.startDatePicker);
            sb.append(getChargeType()).append(" must have a start date.\n");
            result = false;
        }
        if (!ErrorChecker.checkValidDateInput(binding.endDatePicker, true)){
            setViewRed(binding.endDatePicker);
            sb.append("Invalid end date (you should never see this).\n");
            result = false;
        }
        if (!ErrorChecker.checkValidSpinnerInput(binding.frequencyDropDown)){
            setViewRed(binding.frequencyDropDown);
            sb.append("Frequency option must be selected\n");
            result = false;
        }
        if (!ErrorChecker.checkValidCurrencyInput(binding.minimumPaymentAmount, false)){
            setViewRed(binding.minimumPaymentAmount);
            if (list.getListMode() == ExpenseList.ListMode.DEBTS){
                sb.append("Minimum payment must have a value of 0 or more.\n");
            } else {
                sb.append(getChargeType()).append(" amount must have a value of 0 or more.\n");
            }
            result = false;
        }
        if (list.getListMode() == ExpenseList.ListMode.DEBTS){
            if (!ErrorChecker.checkValidCurrencyInput(binding.budgetedPaymentAmount, true)){
                setViewRed(binding.budgetedPaymentAmount);
                sb.append("Budgeted payments must have a value of 0 or more.\n");
                result = false;
            }
            if (!ErrorChecker.checkValidCurrencyInput(binding.principleAmount, false)){
                setViewRed(binding.principleAmount);
                sb.append("Principle amount must have a value of 0 or more.\n");
                result = false;
            }
            if (!ErrorChecker.checkValidPercentageInput(binding.interestRateAmount, false)){
                setViewRed(binding.interestRateAmount);
                sb.append("Interest rate must have a value between 0 and 100\n");
                result = false;
            }
            if (! ErrorChecker.checkValidCurrencyInput(binding.creditCardLimitAmount, true)){
                setViewRed(binding.creditCardLimitAmount);
                sb.append("Credit card limit must have a value of 0 or more.\n");
                result = false;
            }
        }
        binding.errorInfoBlock.setText(sb.toString());
        return result;
    }

    @Override
    protected void onError() {
        super.onError();
        Animation shakeAnim = AnimationUtils.loadAnimation(getContext(), R.anim.shake);
        requireView().startAnimation(shakeAnim);
        binding.errorInfoBlock.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    @Override
    public void AddNewListItem() {
        ExpenseItem item = CreateExpenseItem();
        list.addItem(item);
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.EXPENSE_LIST_ADD;
        EDIT = MenuState.EXPENSE_LIST_EDIT;
        NORMAL = MenuState.EXPENSE_LIST_NORMAL;
        SELECT_MODE = MenuState.EXPENSE_LIST_SELECT_MODE;
        parent = R.id.action_return_to_expense_main;
        addPane = binding.expenseItemAdd;
        FirstInput = binding.expenseName;
    }

    @Override
    protected void resetInputs(){
        binding.expenseItemAdd.setVisibility(View.GONE);
        binding.errorInfoBlock.setVisibility(View.GONE);
        binding.expenseName.setText("");
        binding.expenseCompany.setText("");
        binding.startDatePicker.setText("");
        binding.endDatePicker.setText("");
        binding.frequencyDropDown.setSelection(0);
        binding.minimumPaymentAmount.setText("");
        binding.budgetedPaymentAmount.setText("");
        binding.principleAmount.setText("");
        binding.interestRateAmount.setText("");
        binding.creditCardLimitAmount.setText("");
        resetAllViewColors();
    }

    @Override
    protected void loadEditItemOnAddPane() {
        binding.expenseName.setText(editItem.getContents());
        binding.expenseCompany.setText(editItem.getCompany());
        binding.startDatePicker.setText(
                editItem.getStartDate()
                        .format(DateTimeFormatter.ofPattern("MM/dd/yyyy"))
        );
        if (editItem.getEndDate() != null){
            binding.endDatePicker.setText(
                    editItem.getEndDate()
                            .format(DateTimeFormatter.ofPattern("MM/dd/yyyy"))
            );
        }
        binding.frequencyDropDown.setSelection(editItem.getCurrentChargeInfo().getFrequency().index);
        binding.minimumPaymentAmount.setText(String.valueOf(editItem.getCurrentChargeInfo().getCurrentMinimumChargeAmount()));
        if(editItem instanceof DebtItem){
            binding.budgetedPaymentAmount.setText(String.valueOf(editItem.getCurrentChargeInfo().getCurrentBudgetedAmount()));
            binding.principleAmount.setText(String.valueOf(((DebtItem) editItem).getPrinciple()));
            binding.interestRateAmount.setText(String.valueOf(((DebtItem) editItem).getInterestRate()));
            if (editItem instanceof CreditItem){
                binding.creditCardLimitAmount.setText(String.valueOf(((CreditItem) editItem).getCreditLimit()));
            }
        }
    }


    private String getChargeType(){
        if (list.getListMode() == ExpenseList.ListMode.INCOME) return "Income source";
        else return "Charge";
    }

    private String getMinimumPaymentAmountHint(){
        switch (list.getListMode()){
            case INCOME:
                return "Takehome Paycheck amount (Required)";
            case BILLS:
                return "Charge Amount (Required)";
            case DEBTS:
                return "Minimum Payment amount (Required)";
        }
        return "";
    }

    private void setViewRed(View view){
        view.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.red)));
    }

    private void resetAllViewColors(){
        returnViewColor(binding.expenseName);
        returnViewColor(binding.expenseCompany);
        returnViewColor(binding.startDatePicker);
        returnViewColor(binding.endDatePicker);
        returnViewColor(binding.frequencyDropDown);
        returnViewColor(binding.minimumPaymentAmount);
        returnViewColor(binding.budgetedPaymentAmount);
        returnViewColor(binding.principleAmount);
        returnViewColor(binding.interestRateAmount);
        returnViewColor(binding.creditCardLimitAmount);
    }

    private void returnViewColor(View view){
        view.setBackgroundTintList(null);
    }

    private ExpenseItem CreateExpenseItem(){
        ExpenseItem item;
        String name = binding.expenseName.getText().toString();
        String company = binding.expenseCompany.getText().toString();
        double chargeAmount = Double.parseDouble(
                binding.minimumPaymentAmount.getText().toString()
        );
        Frequency frequency = Frequency.getFrequencyByLabel(
                binding.frequencyDropDown.getSelectedItem().toString()
        );
        LocalDate startDate = LocalDate.parse(
                binding.startDatePicker.getText().toString(),
                DateTimeFormatter.ofPattern("MM/dd/yyyy")
        );
        if (list.getListMode() == ExpenseList.ListMode.DEBTS){
            double principle = Double.parseDouble(
                    binding.principleAmount.getText().toString()
            );
            double interestRate = Double.parseDouble(
                    binding.interestRateAmount.getText().toString()
            );
            if (binding.creditCardLimitAmount.getText().toString().isBlank()){
                item = new DebtItem(name, chargeAmount, frequency, principle, interestRate, startDate);
            } else {
                double creditLimit = Double.parseDouble(
                        binding.creditCardLimitAmount.getText().toString()
                );
                item = new CreditItem(name, chargeAmount, frequency, principle, interestRate,
                        creditLimit, startDate);
            }
        }
        else {
            ExpenseItem.ExpenseType type = ExpenseItem.ExpenseType.Bill;
            if (list.getListMode() == ExpenseList.ListMode.INCOME) type = ExpenseItem.ExpenseType.Income;
            item = new ExpenseItem(name, type, chargeAmount, frequency, startDate);
        }
        item.setCompany(company);
        if (!binding.endDatePicker.getText().toString().isBlank()){
            item.getCurrentChargeInfo().setEndDate(
                    LocalDate.parse(
                            binding.endDatePicker.getText().toString(),
                            DateTimeFormatter.ofPattern("MM/dd/yyyy")
                    )
            );
        }
        if (list.getListMode() == ExpenseList.ListMode.DEBTS
                && !binding.budgetedPaymentAmount.getText().toString().isBlank()){
            item.getCurrentChargeInfo().setCurrentBudgetedAmount(
                    Double.parseDouble(
                            binding.budgetedPaymentAmount.getText().toString()
                    )
            );
        }
        return item;
    }



}