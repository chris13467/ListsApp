package com.Monsoon.lists.Lists;

import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.data.Repairable;

import java.io.Serializable;
import java.util.AbstractList;
import java.util.Random;

public abstract class baseList implements Serializable, Repairable {
    protected long id;
    protected String listType_;
    protected String name_;
    protected AbstractList<BaseListItem> items_;
    protected BaseListItem currentItem_;
    protected boolean firstLoad;
    private boolean isSelected;
    private static final long serialVersionUID = 1L;

    //Constructors
    public baseList() {
        name_ = "";
        listType_ = Constants.ABSTRACT;
        currentItem_ = null;
        isSelected = false;
        this.firstLoad = true;
    }
    public baseList(String name) {
        this.name_ = name;
        listType_ = Constants.ABSTRACT;
        currentItem_ = null;
        isSelected = false;
        this.firstLoad = true;
    }

    public boolean isSelected(){
        return isSelected;
    }

    public void setSelected(boolean b){
        isSelected = b;
    }

    //Getters

    public String getListType() {
        return listType_;
    }

    public String getName(){
        return name_;
    }
    public long getId(){ return id; }
    public void setId(long id){
        this.id = id;
    }

    public AbstractList<BaseListItem> getList(){
        return items_;
    }

    public BaseListItem getSelected(){
        for (BaseListItem i : items_){
            if (i.isSelected()) {
                return i;
            }
        }
        return new BaseListItem();
    }

    //Setters
    public void setName_(String name){
        this.name_ = name;
    }

    //Abstract
    public void addItem(BaseListItem item){
        items_.add(item);
    }
    public boolean removeItem(BaseListItem item){
        if (item == currentItem_) {
            for (BaseListItem i : items_){
                if (i != item) {
                    currentItem_ = i;
                    break;
                }
            }
        }
        return items_.remove(item);
    }
    public boolean removeItem(String contents){
        int index = -1;
        boolean found = false;
        for (int i = 0; i < items_.size(); i++){
            if (items_.get(i).getContents().equals(contents)){
                index = i;
                found = true;
                break;
            }
        }
        items_.remove(index);
        return found;
    }
    public boolean removeItem(int position){
        if (position >= items_.size() || position < 0) return false;
        items_.remove(position);
        return true;
    }

    public BaseListItem getRandomItem(){
        Random rand = new Random();
        return items_.get(rand.nextInt(items_.size()));
    }

    public BaseListItem getNextItem(){
        return items_.get(0);
    }

    public int getNumSelected(){
        int count = 0;
        for (BaseListItem i : items_){
            if (i.isSelected()) count++;
        }
        return count;
    }

    public void deleteSelected(){
        for (int i = items_.size() - 1; i >= 0; i--){
            if (items_.get(i).isSelected()) removeItem(i);
        }
    }

    public void clearSelections(){
        for (BaseListItem i : items_){
            i.setSelected(false);
        }
    }

    public boolean isFirstLoad(){
        return this.firstLoad;
    }

    public void onFirstLoad(){
        this.firstLoad = false;
    }

    /**
     * Called after loading from the database or a backup. Fills in anything older data didn't
     * have. Subclasses that add fields can override this (call super first).
     */
    @Override
    public void afterLoad(){
        if (name_ == null) name_ = "";
        // Keep the type string in step with the class actually loaded. This also covers a list
        // whose saved type was unknown and fell back to BasicList.
        try {
            listType_ = getClass().getDeclaredConstructor().newInstance().listType_;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            if (listType_ == null) listType_ = Constants.ABSTRACT;
        }
    }

}
