package com.Monsoon.lists.fragments.BookSeriesFragments;

import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Monsoon.lists.Adapters.BookSeriesAdapters.BookSeriesListAdapter;

import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.BookSeriesItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.FragmentBookSeriesListBinding;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Popup.Popups;
import com.Monsoon.lists.util.Tags;

public class BookSeriesListFragment extends AbstractListFragment<FragmentBookSeriesListBinding,
        BookSeriesList, BookSeriesItem, BookSeriesListAdapter.ViewHolder> {

    private Tags newBookTags;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentBookSeriesListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    protected void onChildViewCreated() {
        binding.bookSeriesListView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookSeriesListAdapter(list, new onListItemClickedListener<BookSeriesItem>() {
            @Override
            public void onItemClick(BookSeriesItem item) {
                list.setCurrentItem(item);
                NavHostFragment.findNavController(BookSeriesListFragment.this).
                        navigate(R.id.action_load_book_series);
            }

            @Override
            public void onItemLongClick(BookSeriesItem item) {
                onListItemClicked();
            }

            @Override
            public void onItemSelected(BookSeriesItem item) {
                //not used
            }
        });
        binding.bookSeriesListView.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    protected void OnDropClearView() {
        //not used
    }

    @Override
    protected boolean ErrorCheckInputs() {
        //todo
        return true;
    }

    @Override
    public void AddNewListItem() {
        list.addItem(new BookSeriesItem(binding.bookSeriesItemContentInput.getText().toString()));
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.BOOK_SERIES_LIST_ADD;
        EDIT = MenuState.BOOK_SERIES_LIST_EDIT;
        NORMAL = MenuState.BOOK_SERIES_LIST_NORMAL;
        SELECT_MODE = MenuState.BOOK_SERIES_LIST_SELECT_MODE;
        parent = R.id.action_return_to_lists_of_lists;
        addPane = binding.bookSeriesItemAdd;
        FirstInput = binding.bookSeriesItemContentInput;
    }

    @Override
    protected void resetInputs() {
        binding.bookSeriesItemContentInput.setText("");
        binding.bookSeriesItemAdd.setVisibility(View.GONE);
    }

    @Override
    protected void loadEditItemOnAddPane() {
        binding.bookSeriesItemContentInput.setText(editItem.getContents());
    }

    @Override
    public void OnAddToOtherPressed() {
        editItem = (BookSeriesItem) list.getSelected();
        mainActivityCallback.getPopupGenerator().showMoveListSelector(
                mainActivityCallback.getUserLists(),
                list, editItem,
                new Popups.PopupCallback() {
                    @Override
                    public void onListSelected(ListOfListsWrapper list) {
                        BookSeriesListFragment.this.list.removeItem(editItem);
                        editItem.setSelected(false);
                        switch (list.getList().getListType()){
                            case Constants.BOOK_SERIES:
                                list.getList().addItem(editItem);
                                break;
                            default:
                                Log.d("ERROR", "onListSelected: Incompatible List types");
                        }

                        adapter.notifyDataSetChanged();
                        mainActivityCallback.OnListChange();
                        exitSelectMode();
                    }
                }
        );
    }



    @Override
    public void LoadBookReleaseTracker() {
        NavHostFragment.findNavController(BookSeriesListFragment.this).
                navigate(R.id.action_load_series_release_tracker);
    }

    @Override
    public void OnChangeTitle() {
        if (mainActivityCallback.getMenuState() == MenuState.BOOK_SERIES_LIST_NORMAL){
            super.OnChangeTitle();
        } else if (mainActivityCallback.getMenuState() == MenuState.BOOK_SERIES_LIST_SELECT_MODE){
            mainActivityCallback.getPopupGenerator().showTextInputDialog(getString(R.string.enter_book_series_title), getString(R.string.enter_title), new Popups.PopupCallback() {
                @Override
                public void onStringInput(String s) {
                    list.getSelected().setContents(s);
                    adapter.notifyDataSetChanged();
                    mainActivityCallback.OnListChange();
                    exitSelectMode();
                }
            });
        }
    }
}