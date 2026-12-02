package com.Monsoon.lists.fragments.BookSeriesFragments;

import android.content.res.ColorStateList;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.Monsoon.lists.Adapters.BookSeriesAdapters.BooksInSeriesAdapter;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Util;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.BookSeriesItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.Lists.BookList;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.FragmentBookSeriesBinding;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Popup.Popups;
import com.Monsoon.lists.util.Tags;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BookSeriesFragment extends AbstractListFragment<FragmentBookSeriesBinding, BookSeriesList, BookItem, BooksInSeriesAdapter.ViewHolder> {
    private BookSeriesItem item;
    private BooksInSeriesAdapter bAdapter, uAdapter;
    private Tags newBookTags;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentBookSeriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void onChildViewCreated() {
        item = list.getCurrentItem();
        mainActivityCallback.changeToolbarTitle(item.getContents());
        binding.booksInSeriesView.setLayoutManager(new LinearLayoutManager(requireContext()));
        bAdapter = new BooksInSeriesAdapter(item.getBookList(), new onListItemClickedListener<BookItem>() {
            @Override
            public void onItemClick(BookItem item) {
                OnSelectModeEntered();
            }

            @Override
            public void onItemLongClick(BookItem item) {

            }

            @Override
            public void onItemSelected(BookItem item) {
                notifiyDatasetChanged();
            }
        });
        binding.booksInSeriesView.setAdapter(bAdapter);
        setupDragAndDrop(binding.booksInSeriesView);


        binding.newBookNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mainActivityCallback.getPopupGenerator().showNumberPickerDialog(
                        Integer.parseInt(binding.newBookNumber.getText().toString()),
                        item.getBookList().getList().size() +
                                item.getUpcomingBooks().getList().size() + 1,
                        new Popups.PopupCallback() {
                            @Override
                            public void onNumberSelected(int num) {
                                binding.newBookNumber.setText(String.valueOf(num));
                            }
                        }
                );
            }
        });

        binding.bookReleaseDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mainActivityCallback.getPopupGenerator().showDatePickerDialog(new Popups.PopupCallback() {

                    @Override
                    public void onDateSelected(String date) {
                        binding.bookReleaseDatePicker.setText(date);
                    }
                });
            }
        });

        uAdapter = new BooksInSeriesAdapter(item.getUpcomingBooks(), new onListItemClickedListener<BookItem>() {
            @Override
            public void onItemClick(BookItem item) {
                OnSelectModeEntered();
            }

            @Override
            public void onItemLongClick(BookItem item) {

            }

            @Override
            public void onItemSelected(BookItem item) {
                BookSeriesFragment.this.item.moveBookFromUpcomingToSeries(item);
                notifiyDatasetChanged();
            }
        });
        uAdapter.setPositionOffset(item.getBookList().getList().size()+1);
        binding.upcomingBooksInSeriesView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.upcomingBooksInSeriesView.setAdapter(uAdapter);

        loadDataOnViews();
    }

    @Override
    protected void OnDropClearView() {
        item.getBookList().reassignPositions();
        loadDataOnViews();
    }

    @Override
    protected boolean ErrorCheckInputs() {
        //Todo
        return true;
    }

    @Override
    public void OnAddPressed() {
        super.OnAddPressed();
        binding.newBookNumber.setText(String.valueOf(list.getCurrentItem().getNumberOfReleasedBooks()
                + list.getCurrentItem().getUpcomingBooks().getList().size() + 1));
        bAdapter.setItemsClickable(false);
        uAdapter.setItemsClickable(false);
    }

    @Override
    public void AddNewListItem() {
        if (mainActivityCallback.getMenuState() == MenuState.BOOK_SERIES_EDIT){
            if (editItem.isUpcoming()) item.removeBookFromUpcomingBooks(editItem);
            else item.removeBookFromBookSeries(editItem);
        }
        BookItem book = new BookItem(
                binding.bookTitleInput.getText().toString(),
                newBookTags
        );
        // set book release date to data picker date
        String releaseDate = binding.bookReleaseDatePicker.getText().toString();
        if (!releaseDate.isEmpty()){
            book.setReleaseDate(LocalDate.parse(releaseDate, DateTimeFormatter.ofPattern(Constants.DATE_FORMAT)));
        }
        // if upcoming put upcoming in front of name
        book.setUpcoming(binding.isUpcoming.isChecked());
        // add series title to book
        book.setSeriesTitle(item.getContents());
        // add new book to series
        item.addBook(book, Integer.parseInt(binding.newBookNumber.getText().toString()));
        // notify the adapter
        bAdapter.onDataChanged(item.getBookList());
        mainActivityCallback.OnListChange();
        mainActivityCallback.onMenuContextChanged(MenuState.BOOK_SERIES_NORMAL);
        bAdapter.setItemsClickable(true);
        uAdapter.setItemsClickable(true);
        hideAddBookPane();
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.BOOK_SERIES_ADD;
        EDIT = MenuState.BOOK_SERIES_EDIT;
        NORMAL = MenuState.BOOK_SERIES_NORMAL;
        SELECT_MODE = MenuState.BOOK_SERIES_SELECT_MODE;
        parent = R.id.action_return_to_book_series_list;
    }

    @Override
    protected void resetInputs() {
        hideAddBookPane();
        bAdapter.setItemsClickable(true);
        uAdapter.setItemsClickable(true);
    }

    @Override
    protected void loadEditItemOnAddPane() {
        binding.newBookNumber.setText(String.valueOf(editItem.getPosition() + 1));
        binding.bookTitleInput.setText(editItem.getContents());
        binding.isUpcoming.setChecked(editItem.isUpcoming());
        if (editItem.getReleaseDate() != null)
            binding.bookReleaseDatePicker.setText(editItem.getReleaseDate()
                    .format(DateTimeFormatter.ofPattern(Constants.DATE_FORMAT)));
    }

    @Override
    public void OnEditPressed() {
        super.OnEditPressed();
        bAdapter.setItemsClickable(false);
        uAdapter.setItemsClickable(false);
    }

    @Override
    public void OnDeletePressed() {
        item.deleteSelections();
        notifiyDatasetChanged();
    }



    @Override
    public void OnAddToOtherPressed() {
        editItem = item.getSelected();
        mainActivityCallback.getPopupGenerator().showMoveListSelector(
                mainActivityCallback.getUserLists(),
                list, editItem,
                new Popups.PopupCallback() {
                    @Override
                    public void onListSelected(ListOfListsWrapper list) {
                        switch (list.getList().getListType()){
                            case Constants.BOOK:
                                String bookName = editItem.getContents().isBlank()
                                        ? getString(R.string.series_book_name,
                                                editItem.getSeriesTitle(), editItem.getPosition() + 1)
                                        : getString(R.string.series_book_name_with_title,
                                                editItem.getSeriesTitle(), editItem.getPosition() + 1,
                                                editItem.getContents());
                                BookItem book = new BookItem(bookName, editItem.getTags());
                                if (list.getList() instanceof BookList){
                                    ((BookList)list.getList()).addItem(book, 1);
                                }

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

                        mainActivityCallback.OnListChange();
                        exitSelectMode();
                    }
                }
        );
    }

    @Override
    public void EstimateReleaseDate() {
        item.estimateNewReleaseDate();
        notifiyDatasetChanged();
    }

    @Override
    protected void bindTagTextToView(SpannableString spannableString) {
        binding.bookSeriesTagsTextView.setText(spannableString);
        binding.bookSeriesTagsTextView.setMovementMethod(LinkMovementMethod.getInstance());
    }

    @Override
    protected void ResolveTagsSelected(ArrayList<String> newTags) {
        newBookTags = new Tags();
        newBookTags.addTags(newTags);
        item.setTags(newBookTags);
        mainActivityCallback.OnSettingsChanged();
        mainActivityCallback.OnListChange();
        notifiyDatasetChanged();
    }

    private void hideAddBookPane(){
        binding.addBookPane.setVisibility(View.GONE);
        binding.newBookNumber.setText("1");
        binding.bookTitleInput.setText("");
        binding.isUpcoming.setChecked(false);
        binding.bookReleaseDatePicker.setText("");
        notifiyDatasetChanged();
    }

    @Override
    protected void onItemMove(int fromPosition, int toPosition) {
        bAdapter.onItemMove(fromPosition, toPosition);
    }

    @Override
    protected void onClearView(@NonNull RecyclerView.ViewHolder viewHolder) {
        viewHolder.itemView.setAlpha(1.0f);
        OnDropClearView();
        notifiyDatasetChanged();
    }

    protected void loadDataOnViews(){
        binding.seriesAuthorTextView.setText(getString(R.string.author_value, item.getAuthor()));
        binding.numBooksTextView.setText(getString(R.string.books_read_count,
                item.getNumberOfReadBooks(), item.getNumberOfReleasedBooks()));
        if (item.getNumberOfReadBooks() == item.getNumberOfReleasedBooks() && item.hasUpcomingBook())
            binding.diamondIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.read_with_upcoming)));
        else if (item.getNumberOfReadBooks() == item.getNumberOfReleasedBooks())
            binding.diamondIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.read_no_upcoming)));
        else if (item.hasUpcomingBook())
            binding.diamondIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.not_read_with_upcoming)));
        else
            binding.diamondIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.not_read_no_upcoming)));
        if (item.hasUpcomingBook()){
            if (item.getNextUpcomingBook().getReleaseDate() != null) {
                binding.nextUpcomingReleaseTextView.setVisibility(View.VISIBLE);
                binding.nextUpcomingReleaseTextView.setText(getString(R.string.next_upcoming_release,
                        Util.getDateString(item.getNextUpcomingBook().getReleaseDate())));
            }
            binding.upcomingSectionBooks.setVisibility(View.VISIBLE);
        }
        else if (item.getEstimatedNewReleaseDate() != null){
            binding.nextUpcomingReleaseTextView.setVisibility(View.VISIBLE);
            binding.nextUpcomingReleaseTextView.setText(getString(R.string.next_estimated_release,
                    Util.getDateString(item.getEstimatedNewReleaseDate())));
        }
        else {
            binding.nextUpcomingReleaseTextView.setVisibility(View.GONE);
            binding.upcomingSectionBooks.setVisibility(View.GONE);
        }
        setTagText(item.getTags());
    }

    protected void notifiyDatasetChanged(){
        uAdapter.setPositionOffset(item.getBookList().getList().size()+1);
        bAdapter.notifyDataSetChanged();
        uAdapter.notifyDataSetChanged();
        loadDataOnViews();
        mainActivityCallback.OnListChange();
    }

    protected void OnSelectModeEntered(){
        mainActivityCallback.onMenuContextChanged(MenuState.BOOK_SERIES_SELECT_MODE);
        bAdapter.changeSelectMode(true);
        uAdapter.changeSelectMode(true);
        notifiyDatasetChanged();
    }

    @Override
    protected void exitSelectMode() {
        mainActivityCallback.onMenuContextChanged(NORMAL);
        bAdapter.changeSelectMode(false);
        uAdapter.changeSelectMode(false);
        bAdapter.notifyDataSetChanged();
        uAdapter.notifyDataSetChanged();
        item.clearSelections();
    }

    @Override
    public void OnChangeTitle() {
        if (mainActivityCallback.getMenuState() == MenuState.BOOK_SERIES_NORMAL){
            mainActivityCallback.getPopupGenerator().showTextInputDialog(getString(R.string.enter_book_series_title), getString(R.string.enter_title), new Popups.PopupCallback() {
                @Override
                public void onStringInput(String s) {
                    list.getCurrentItem().setContents(s);
                    mainActivityCallback.changeToolbarTitle(s);
                    mainActivityCallback.OnListChange();
                    bAdapter.notifyDataSetChanged();
                    uAdapter.notifyDataSetChanged();
                }
            });
        } else if (mainActivityCallback.getMenuState() == MenuState.BOOK_SERIES_SELECT_MODE){
            mainActivityCallback.getPopupGenerator().showTextInputDialog(getString(R.string.enter_book_title_dialog), getString(R.string.enter_title), new Popups.PopupCallback() {
                @Override
                public void onStringInput(String s) {
                    BookItem book = list.getCurrentItem().getSelected();
                    if (book != null){
                        if (book.isUpcoming()){
                            book.setContents(s);
                            uAdapter.notifyDataSetChanged();
                            mainActivityCallback.OnListChange();
                        } else {
                            book.setContents(s);
                            bAdapter.notifyDataSetChanged();
                            mainActivityCallback.OnListChange();
                        }
                    }
                    exitSelectMode();
                }
            });
        }
    }
}