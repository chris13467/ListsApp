package com.Monsoon.lists.fragments.BookSeriesFragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Monsoon.lists.Adapters.BookSeriesAdapters.BooksInSeriesAdapter;
import com.Monsoon.lists.Adapters.BookSeriesAdapters.SeriesTrackerAdapter;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.R;
import com.Monsoon.lists.databinding.FragmentSeriesReleaseTrackerBinding;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.fragments.ParentFragments.AbstractListFragment;
import com.Monsoon.lists.listeners.onListItemClickedListener;
import com.Monsoon.lists.util.Tags;

public class SeriesReleaseTrackerFragment extends AbstractListFragment<FragmentSeriesReleaseTrackerBinding, BookSeriesList, BookItem, BooksInSeriesAdapter.ViewHolder> {

    private Tags newBookTags;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSeriesReleaseTrackerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    protected void onChildViewCreated() {
        mainActivityCallback.onMenuContextChanged(MenuState.BOOK_TRACKER);
        binding.bookListView.setLayoutManager(new LinearLayoutManager(requireContext()));

        SeriesTrackerAdapter uAdapter = new SeriesTrackerAdapter(list.getAllUpcomingBooks(requireContext()), new onListItemClickedListener<BookItem>() {
            @Override
            public void onItemClick(BookItem item) {

            }

            @Override
            public void onItemLongClick(BookItem item) {

            }

            @Override
            public void onItemSelected(BookItem item) {

            }
        });
        binding.bookListView.setAdapter(uAdapter);

        binding.estimatedBookListView.setLayoutManager(new LinearLayoutManager(requireContext()));
        SeriesTrackerAdapter eAdapter = new SeriesTrackerAdapter(list.getAllEstimatedUpcomingBooks(requireContext()), new onListItemClickedListener<BookItem>() {
            @Override
            public void onItemClick(BookItem item) {

            }

            @Override
            public void onItemLongClick(BookItem item) {

            }

            @Override
            public void onItemSelected(BookItem item) {

            }
        });
        binding.estimatedBookListView.setAdapter(eAdapter);

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    @Override
    protected void OnDropClearView() {
        // not used
    }

    @Override
    protected boolean ErrorCheckInputs() {
        return false;
    }

    @Override
    public void AddNewListItem() {
        // not used
    }

    @Override
    protected void SetupRequiredVars() {
        ADD = MenuState.BOOK_TRACKER;
        parent = R.id.action_return_to_book_series_list;
    }

    @Override
    protected void resetInputs() {
        //not used
    }

    @Override
    protected void loadEditItemOnAddPane() {
        // not used
    }


}