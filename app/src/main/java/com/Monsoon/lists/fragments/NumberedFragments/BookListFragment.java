package com.Monsoon.lists.fragments.NumberedFragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.Monsoon.lists.Adapters.NumberedAdapters.BookListAdapter;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.BookSeriesItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.Lists.BookList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.databinding.FragmentBookListBinding;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Popup.Popups;
import com.Monsoon.lists.util.Tags;

import java.util.ArrayList;

public class BookListFragment extends AbstractListFragment<FragmentBookListBinding, BookList, BookItem, BookListAdapter.ViewHolder> {

    private Tags newBookTags;
    private int frontIndex;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentBookListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    protected void onChildViewCreated() {
        binding.bookListView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookListAdapter(list, new onListItemClickedListener<BookItem>() {
            @Override
            public void onItemClick(BookItem item) {
                onListItemClicked();
            }

            @Override
            public void onItemLongClick(BookItem item) {

            }

            @Override
            public void onItemSelected(BookItem item) {

            }
        });
        binding.bookListView.setAdapter(adapter);
        setupDragAndDrop(binding.bookListView);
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
                        }
                );
            }
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void OnAddToOtherPressed() {
        editItem = (BookItem) list.getSelected();
        mainActivityCallback.getPopupGenerator().showMoveListSelector(
                mainActivityCallback.getUserLists(),
                list, editItem,
                new Popups.PopupCallback() {
                    @Override
                    public void onListSelected(ListOfListsWrapper list) {
                        BookListFragment.this.list.removeItem(editItem);
                        editItem.setPosition(1);
                        editItem.setSelected(false);
                        editItem.setLock(false);
                        switch (list.getList().getListType()){
                            case Constants.BOOK:
                                list.getList().addItem(editItem);
                                break;
                            case Constants.BOOK_SERIES:
                                BookSeriesItem newSeries = new BookSeriesItem(editItem.getContents());
                                newSeries.setTags(editItem.getTags());
                                editItem.setSeriesTitle(editItem.getContents());
                                newSeries.addBook(editItem);
                                list.getList().addItem(newSeries);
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
    protected void OnDropClearView() {
        list.reassignPositions();
    }

    @Override
    protected boolean ErrorCheckInputs() {
        //Todo
        return true;
    }

    @Override
    protected void resetInputs(){
        binding.bookItemContentInput.setText("");
        binding.newListNumber.setText("1");
        binding.bookItemAdd.setVisibility(View.GONE);
        mainActivityCallback.getSettings().getUserTages().clearSelections();
    }

    @Override
    protected void loadEditItemOnAddPane() {
        binding.newListNumber.setText(String.valueOf(editItem.getPosition() + 1));
        binding.bookItemContentInput.setText(editItem.getContents());
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.BOOK_LIST_ADD;
        EDIT = MenuState.BOOK_LIST_EDIT;
        NORMAL = MenuState.BOOK_LIST_NORMAL;
        SELECT_MODE = MenuState.BOOK_LIST_SELECT_MODE;
        parent = R.id.action_return_to_lists_of_lists;
        addPane = binding.bookItemAdd;
        FirstInput = binding.bookItemContentInput;
    }

    @Override
    public void OnAddPressed() {
        super.OnAddPressed();
        newBookTags = new Tags();
        if (mainActivityCallback.getMenuState() == EDIT){
            newBookTags.addTags(editItem.getTags().getList());
        }
        setTagText(newBookTags);
    }

    @Override
    public void AddNewListItem() {
        list.addItem(new BookItem(
                binding.bookItemContentInput.getText().toString(), newBookTags),
                Integer.parseInt(binding.newListNumber.getText().toString())
        );
    }


    @Override
    public void OnMoveToFrontPressed() {
        BookItem item = (BookItem) list.getSelected();
        frontIndex = 0;
        while (frontIndex < list.getList().size() &&
                ((BookItem)list.getList().get(frontIndex)).isLocked()) frontIndex++;
        if (!item.isLocked() && frontIndex < list.getList().size()) {
            adapter.onItemMove(item.getPosition(), frontIndex);
            list.reassignPositions();
            new Handler(Looper.getMainLooper()).postDelayed(() -> exitSelectMode(), 250);
            mainActivityCallback.OnListChange();
        }
    }

    @Override
    public void OnMoveToBackPressed() {
        BookItem item = (BookItem) list.getSelected();
        int backIndex = list.getList().size() - 1;
        while (backIndex > 0 &&
                ((BookItem)list.getList().get(backIndex)).isLocked()) backIndex--;
        if (!item.isLocked() && backIndex > 0) {
            adapter.onItemMove(item.getPosition(), backIndex);
            list.reassignPositions();
            new Handler(Looper.getMainLooper()).postDelayed(()->exitSelectMode(), 250);
            mainActivityCallback.OnListChange();
        }
    }

    @Override
    public void OnRandomToFront() {
        BookItem item = (BookItem) list.getRandomItem();
        frontIndex = 0;
        while (frontIndex < list.getList().size() &&
                ((BookItem)list.getList().get(frontIndex)).isLocked()) frontIndex++;
        if (!item.isLocked() && frontIndex < list.getList().size()) {
            adapter.onItemMove(item.getPosition(), frontIndex);
            list.reassignPositions();
            new Handler(Looper.getMainLooper()).postDelayed(() -> exitSelectMode(), 250);
            mainActivityCallback.OnListChange();
        }
    }

    @Override
    public void OnRandomTagToFront() {
        frontIndex = 0;
        while (frontIndex < list.getList().size() &&
                ((BookItem)list.getList().get(frontIndex)).isLocked()) frontIndex++;
        mainActivityCallback.getPopupGenerator().showTagsPickerDialog(
                mainActivityCallback.getSettings().getUserTages(),
                true,
                new Popups.PopupCallback() {

                    @Override
                    public void onTagsSelected(ArrayList<String> newTags) {
                        BookItem item = (BookItem) list.getRandomItem(newTags.get(0));
                        if (item == null)
                            Toast.makeText(requireContext(), R.string.no_books_with_tag, Toast.LENGTH_SHORT).show();
                        else if (!item.isLocked() && frontIndex < list.getList().size()){
                            adapter.onItemMove(item.getPosition(), frontIndex);
                            list.reassignPositions();
                            new Handler(Looper.getMainLooper()).postDelayed(() -> exitSelectMode(), 250);
                            mainActivityCallback.OnListChange();
                        }
                    }
                }
        );
    }

    @Override
    public void OnAllTagToFront() {
        mainActivityCallback.getPopupGenerator().showTagsPickerDialog(
                mainActivityCallback.getSettings().getUserTages(),
                true,
                new Popups.PopupCallback() {
                    @Override
                    public void onTagsSelected(ArrayList<String> newTags) {
                        list.taggedItemsToTop(newTags.get(0));
                        list.reassignPositions();
                        new Handler(Looper.getMainLooper()).postDelayed(() -> exitSelectMode(), 250);
                        mainActivityCallback.OnListChange();
                    }
                }
        );
    }


    @Override
    protected void bindTagTextToView(SpannableString spannableString) {
        binding.bookTagsTextView.setText(spannableString);
        binding.bookTagsTextView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    @Override
    protected void ResolveTagsSelected(ArrayList<String> newTags) {
        newBookTags = new Tags();
        newBookTags.addTags(newTags);
        setTagText(newBookTags);
        mainActivityCallback.OnSettingsChanged();
    }

}