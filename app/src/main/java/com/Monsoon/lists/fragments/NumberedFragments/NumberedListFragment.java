package com.Monsoon.lists.fragments.NumberedFragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Monsoon.lists.Adapters.NumberedAdapters.NumberedListAdapter;
import com.Monsoon.lists.ListItems.NumberedItem;
import com.Monsoon.lists.Lists.NumberedList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.NumberedListFragmentBinding;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Popup.Popups;

public class NumberedListFragment extends AbstractListFragment<NumberedListFragmentBinding, NumberedList, NumberedItem, NumberedListAdapter.ViewHolder> {


    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
      binding = NumberedListFragmentBinding.inflate(inflater, container, false);
      return binding.getRoot();
    }

    @Override
    protected void onChildViewCreated() {
        binding.queueListView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NumberedListAdapter(list, new onListItemClickedListener<NumberedItem>() {
            @Override
            public void onItemClick(NumberedItem item) {
                onListItemClicked();
            }

            @Override
            public void onItemLongClick(NumberedItem item) {

            }

            @Override
            public void onItemSelected(NumberedItem item) {

            }
        });
        binding.queueListView.setAdapter(adapter);
        setupDragAndDrop(binding.queueListView);
        binding.newListNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mainActivityCallback.getPopupGenerator().showNumberPickerDialog(
                        Integer.parseInt(binding.newListNumber.getText().toString()),
                        list.getList().size() + 1,
                        new Popups.PopupCallback() {
                            @Override
                            public void onNumberSelected(int num) {
                                binding.newListNumber.setText(String.valueOf(num));
                            }
                        });
            }
        });

    }

    @Override
    protected void OnDropClearView() {
        list.reassignPositions();
    }

    @Override
    protected boolean ErrorCheckInputs() {
        //Todo
        return true;
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    @Override
    public void AddNewListItem() {
        list.addItem(new NumberedItem(
                binding.numberedItemContentInput.getText().toString()),
                Integer.parseInt(binding.newListNumber.getText().toString()));
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.NUMBERED_LIST_ADD_ITEM;
        EDIT = MenuState.NUMBERED_LIST_EDIT_ITEM;
        NORMAL = MenuState.NUMBERED_LIST_NORMAL;
        SELECT_MODE = MenuState.NUMBERED_LIST_SELECT_MODE;
        parent = R.id.action_return_to_lists_of_lists;
        addPane = binding.numberedItemAdd;
        FirstInput = binding.numberedItemContentInput;
    }

    @Override
    protected void resetInputs() {
        binding.numberedItemContentInput.setText("");
        binding.newListNumber.setText("1");
        binding.numberedItemAdd.setVisibility(View.GONE);
    }

    @Override
    protected void loadEditItemOnAddPane() {
        binding.newListNumber.setText(String.valueOf(editItem.getPosition() + 1));
        binding.numberedItemContentInput.setText(editItem.getContents());
    }


    @Override
    public void OnMoveToFrontPressed() {
        NumberedItem item = (NumberedItem) list.getSelected();
        adapter.onItemMove(item.getPosition(), 0);
        list.reassignPositions();
        new Handler(Looper.getMainLooper()).postDelayed(()->exitSelectMode(), 250);
        mainActivityCallback.OnListChange();
    }

    @Override
    public void OnMoveToBackPressed() {
        NumberedItem item = (NumberedItem) list.getSelected();
        adapter.onItemMove(item.getPosition(), list.getList().size() - 1);
        list.reassignPositions();
        new Handler(Looper.getMainLooper()).postDelayed(()->exitSelectMode(), 250);
        mainActivityCallback.OnListChange();
    }

    @Override
    public void OnRandomToFront() {
        NumberedItem item = (NumberedItem) list.getRandomItem();
        adapter.onItemMove(item.getPosition(), 0);
        list.reassignPositions();
        new Handler(Looper.getMainLooper()).postDelayed(()->exitSelectMode(), 250);
        mainActivityCallback.OnListChange();
    }


}