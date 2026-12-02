package com.Monsoon.lists.ListItems;

import com.Monsoon.lists.data.Repairable;

import java.io.Serializable;

public class BaseListItem implements Serializable, Repairable {
    protected String contents_;
    protected boolean selected_;
    protected boolean clickable;
    private static final long serialVersionUID = 1L;

    public BaseListItem(){
        contents_ = "";
        selected_ = false;
        clickable = true;
    }

    public BaseListItem(String contents){
        contents_ = contents;
        selected_ = false;
        clickable = true;
    }

    public String getContents() {
        return contents_;
    }

    public void setContents(String contents) {
        this.contents_ = contents;
    }

    public void setSelected(boolean b){
        this.selected_ = b;
    }

    public boolean isSelected(){
        return this.selected_;
    }
    public void setClickable(boolean clickable){
        this.clickable = clickable;
    }
    public boolean isClickable() {
        return clickable;
    }

    /** Called after loading from the database or a backup; see baseList.afterLoad(). */
    @Override
    public void afterLoad() {
        if (contents_ == null) contents_ = "";
    }
}
