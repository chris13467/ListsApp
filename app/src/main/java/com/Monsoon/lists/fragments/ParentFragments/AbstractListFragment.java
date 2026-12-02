package com.Monsoon.lists.fragments.ParentFragments;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.Monsoon.lists.Adapters.ParentAdapters.AbstractListAdapter;
import com.Monsoon.lists.Adapters.ParentAdapters.ListsViewHolder;
import com.Monsoon.lists.ListItems.NumberedItem;
import com.Monsoon.lists.fragments.ListOfListFragments.ListOfListsFragment;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.Lists.NumberedList;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.MainActivity;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.listeners.MainActivityCallback;
import com.Monsoon.lists.listeners.OnMenuItemPressed;
import com.Monsoon.lists.util.Popup.Popups;
import com.Monsoon.lists.util.Tags;
import com.Monsoon.lists.R;
import com.Monsoon.lists.util.Util;

import java.util.ArrayList;

abstract public class AbstractListFragment<B, L extends baseList, I extends BaseListItem, VH extends ListsViewHolder<I>> extends Fragment implements OnMenuItemPressed {
    protected B binding;
    protected AbstractListAdapter<L, I, VH> adapter;
    protected L list;
    protected I editItem;
    protected MainActivityCallback mainActivityCallback;
    protected MenuState ADD, EDIT, NORMAL, SELECT_MODE;
    @IdRes
    protected int parent;
    protected View addPane, FirstInput;

    protected abstract void onChildViewCreated();
    protected abstract void OnDropClearView();
    protected abstract boolean ErrorCheckInputs();
    protected abstract void AddNewListItem();
    protected abstract void SetupRequiredVars();
    protected abstract void resetInputs();
    protected abstract void loadEditItemOnAddPane();


    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        requireActivity().getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                OnBackPressed();
            }
        });
        super.onViewCreated(view, savedInstanceState);
        SetupRequiredVars();
        mainActivityCallback = ((MainActivity)requireActivity());
        list = (L) mainActivityCallback.getUserLists().getCurrentList();
        mainActivityCallback.changeToolbarTitle(list.getName());
        mainActivityCallback.setMenuListener(this);
        mainActivityCallback.onMenuContextChanged(NORMAL);
        onChildViewCreated();
        if (list.isFirstLoad()){
            setListTitle();
            list.onFirstLoad();
      }
    }

    protected void exitSelectMode(){
        mainActivityCallback.onMenuContextChanged(NORMAL);
        adapter.changeSelectMode(false);
        adapter.notifyDataSetChanged();
        list.clearSelections();
    }

    protected void setupDragAndDrop(RecyclerView view) {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, // Allowed drag direction
                0 // Swipe directions (0 = disabled)
        ) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                int fromPosition = viewHolder.getAdapterPosition();
                int toPosition = target.getAdapterPosition();

                onItemMove(fromPosition, toPosition);
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // Not used at this time
            }

            @Override
            public void onSelectedChanged(@Nullable RecyclerView.ViewHolder viewHolder, int actionState) {
                super.onSelectedChanged(viewHolder, actionState);
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG){
                    viewHolder.itemView.setAlpha(0.7f);
                }
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                onClearView(viewHolder);
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(view);
    }


    @Override
    public void OnChangeTitle(){
        setListTitle();
    }

    @Override
    public void OnSelectAll(boolean b) {
        for (int i = 0; i < list.getList().size(); i++){
            list.getList().get(i).setSelected(b);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void OnLockChange(boolean locked) {
        if (list instanceof NumberedList){
            ((NumberedList) list).setSelectedLockedState(locked);
        }
        adapter.notifyDataSetChanged();
        mainActivityCallback.OnListChange();
        exitSelectMode();
    }

    @Override
    public void OnAddPressed() {
        addPane.setVisibility(View.VISIBLE);
        FirstInput.requestFocus();
        mainActivityCallback.onMenuContextChanged(ADD);
        if (adapter != null) adapter.setItemsClickable(false);
    }

    @Override
    public void OnDonePressed() {
        if (ErrorCheckInputs()){
            if (mainActivityCallback.getMenuState() == EDIT){
                list.removeItem(editItem);
            }
            AddNewListItem();
            if (adapter != null) adapter.notifyDataSetChanged();
            resetInputs();
            mainActivityCallback.OnListChange();
            mainActivityCallback.onMenuContextChanged(NORMAL);
            adapter.setItemsClickable(true);
        } else {
            onError();
        }
    }

    @Override
    public void OnDeletePressed() {
        list.deleteSelected();
        exitSelectMode();
        mainActivityCallback.OnListChange();
    }

    @Override
    public void OnEditPressed() {
        editItem = (I) list.getSelected();
        OnAddPressed();
        loadEditItemOnAddPane();
        mainActivityCallback.onMenuContextChanged(EDIT);
        mainActivityCallback.OnListChange();
    }

    @Override
    public void OnRandomizePressed() {
        if (list instanceof NumberedList){
            ((NumberedList) list).Randomize(1);
            adapter.notifyDataSetChanged();
            mainActivityCallback.OnListChange();
        }
    }

    @Override
    public void OnBackPressed() {
        if (mainActivityCallback.getMenuState() == NORMAL){
            NavHostFragment.findNavController(this).navigate(parent);
        } else if (mainActivityCallback.getMenuState() == EDIT || mainActivityCallback.getMenuState() == ADD){
            if (mainActivityCallback.getMenuState() == EDIT){
                list.clearSelections();
                if (adapter != null) adapter.notifyDataSetChanged();
            }
            mainActivityCallback.onMenuContextChanged(NORMAL);
            if (adapter != null) adapter.setItemsClickable(true);
            resetInputs();
        } else if (mainActivityCallback.getMenuState() == SELECT_MODE){
            exitSelectMode();
        }
    }

    protected void onError(){
        long pulseWidth = 50;
        mainActivityCallback.VibratePhone(pulseWidth);
        new Handler(Looper.getMainLooper()).postDelayed(() -> mainActivityCallback.VibratePhone(pulseWidth), pulseWidth);
    }

    protected void setTagText(Tags tags){
        String tagText = Util.getTagsString(requireContext(), tags, true);
        SpannableString spannableString = new SpannableString(tagText);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View view) {
                mainActivityCallback.getPopupGenerator().showTagsPickerDialog(
                        mainActivityCallback.getSettings().getUserTages(),
                        false,
                        new Popups.PopupCallback() {
                            @Override
                            public void onTagsSelected(ArrayList<String> newTags) {
                                ResolveTagsSelected(newTags);
                            }
                        }
                );
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setTypeface(Typeface.create(ds.getTypeface(), Typeface.BOLD));
                ds.setUnderlineText(false);
                ds.setColor(Color.BLUE);
            }
        };

        String addTagText = getString(R.string.add_new_tag);
        int startIndex = tagText.lastIndexOf(addTagText);
        int endIndex = startIndex + addTagText.length();

        spannableString.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

       bindTagTextToView(spannableString);

    }

    protected void ResolveTagsSelected(ArrayList<String> newTags){
        // do something when overloaded
    }

    protected void bindTagTextToView(SpannableString spannableString){
        // do something when overloaded
    }

    protected void onItemMove(int fromPosition, int toPosition){
        adapter.onItemMove(fromPosition, toPosition);
    }

    protected void onClearView(@NonNull RecyclerView.ViewHolder viewHolder){
        viewHolder.itemView.setAlpha(1.0f);
        OnDropClearView();
        adapter.notifyDataSetChanged();
    }

    protected void setListTitle(){
        if (!(this instanceof ListOfListsFragment)) {
            mainActivityCallback.getPopupGenerator().showTextInputDialog(getString(R.string.enter_list_title), getString(R.string.enter_title), new Popups.PopupCallback() {
                @Override
                public void onStringInput(String s) {
                    list.setName_(s);
                    mainActivityCallback.changeToolbarTitle(s);
                    mainActivityCallback.OnListChange();
                }
            });
        }
    }

    protected void onListItemClicked(){
        mainActivityCallback.onMenuContextChanged(SELECT_MODE);
        if (adapter != null){
            adapter.changeSelectMode(true);
            adapter.notifyDataSetChanged();
        }

    }

}