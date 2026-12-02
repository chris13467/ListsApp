package com.Monsoon.lists.fragments.ListOfListFragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.Monsoon.lists.Adapters.ListOfListAdapters.ListOfListsAdapter;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.ListOfListsFragmentBinding;
import com.Monsoon.lists.enums.ListType;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Popup.Popups;

public class ListOfListsFragment extends AbstractListFragment<ListOfListsFragmentBinding, ListOfLists, ListOfListsWrapper, ListOfListsAdapter.ViewHolder> {

    ListType createListType;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

      binding = ListOfListsFragmentBinding.inflate(inflater, container, false);
      return binding.getRoot();
    }

    @Override
    protected void onChildViewCreated() {
        mainActivityCallback.changeToolbarTitle(getString(R.string.app_name));
        list = mainActivityCallback.getUserLists();

        adapter = new ListOfListsAdapter(list, new onListItemClickedListener<ListOfListsWrapper>() {
            @Override
            public void onItemClick(ListOfListsWrapper item) {
                loadListOnContext(item);
            }

            @Override
            public void onItemLongClick(ListOfListsWrapper item) {
               onListItemClicked();
            }

            @Override
            public void onItemSelected(ListOfListsWrapper item) {

            }
        });

        binding.ListsView.setAdapter(adapter);
        binding.ListsView.setLayoutManager(new GridLayoutManager(getContext(),
                getResources().getInteger(R.integer.list_grid_columns)));
    }

    @Override
    protected void OnDropClearView() {
        // Drag and Drop not implemented not used
    }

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
    public void OnAddPressed() {
        mainActivityCallback.getPopupGenerator().showListSelectorPickerDialog(new Popups.PopupCallback() {

            @Override
            public void onListTypeSelected(ListType listType) {
                list.CreateList(listType.label, getString(listType.displayName));
                mainActivityCallback.assignIds();
                mainActivityCallback.onMenuContextChanged(MenuState.LIST_OF_LISTS_NORMAL);
                mainActivityCallback.OnListChange();
                new Handler(Looper.getMainLooper()).postDelayed(()->
                        loadListOnContext(new ListOfListsWrapper(
                                mainActivityCallback.getUserLists().getCurrentList())), 250);
            }

        });

    }

    @Override
    public void AddNewListItem() {
        // not Used
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.LIST_OF_LISTS_ADD_LIST;
        EDIT = MenuState.LIST_OF_LISTS_EDIT_LIST;
        NORMAL = MenuState.LIST_OF_LISTS_NORMAL;
        SELECT_MODE = MenuState.LIST_OF_LISTS_SELECT_MODE;
        parent = -1;
    }

    @Override
    protected void resetInputs() {
        //not Used
    }

    @Override
    protected void loadEditItemOnAddPane() {
        //not Used
    }


    private void loadListOnContext(ListOfListsWrapper item){
        mainActivityCallback.getUserLists().setCurrentList(item.getList());
        mainActivityCallback.changeToolbarTitle(item.getList().getName());
        switch (item.getList().getListType()) {
            case Constants.BASIC:
                NavHostFragment.findNavController(ListOfListsFragment.this).
                        navigate(R.id.action_load_basic_list);
                break;
            case Constants.TODO:
                NavHostFragment.findNavController(ListOfListsFragment.this).
                        navigate(R.id.action_load_todo_list);
                break;
            case Constants.NUMBERED:
                NavHostFragment.findNavController(ListOfListsFragment.this).
                        navigate(R.id.action_load_numbered_list);
                break;
            case Constants.BOOK:
                NavHostFragment.findNavController(ListOfListsFragment.this).
                        navigate(R.id.action_load_book_list);
                break;
            case Constants.BOOK_SERIES:
                NavHostFragment.findNavController(ListOfListsFragment.this).
                        navigate(R.id.action_load_book_series_list);
                break;
            case Constants.EXPENSE_LIST:
                NavHostFragment.findNavController(ListOfListsFragment.this).
                        navigate(R.id.action_load_expense_main);
                break;

        }
    }
}