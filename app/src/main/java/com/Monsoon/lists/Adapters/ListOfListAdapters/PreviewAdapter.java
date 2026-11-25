package com.Monsoon.lists.Adapters.ListOfListAdapters;

import static android.content.ContentValues.TAG;

import android.graphics.Paint;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.BookItem;
import com.Monsoon.lists.ListItems.NumberedItem;
import com.Monsoon.lists.ListItems.TodoItem;
import com.Monsoon.lists.Lists.baseList;
import com.Monsoon.lists.R;

public class PreviewAdapter extends RecyclerView.Adapter<PreviewAdapter.ViewHolder> {
    public interface OnItemClickListener {
        void onItemClick();
        void onItemLongClick();
    }

       baseList data;
        OnItemClickListener listener;

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView basicListView;
        public ViewHolder(View itemView){
            super(itemView);
            basicListView = itemView.findViewById(R.id.basic_item_text);


        }
        public void bind(final BaseListItem item, final OnItemClickListener listener) {
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    listener.onItemClick();
                }
            });
            itemView.setOnLongClickListener(new View.OnLongClickListener() {

                @Override
                public boolean onLongClick(View view) {
                    listener.onItemLongClick();
                    return true;
                }
            });
            StringBuilder sb = new StringBuilder();
            switch (data.getListType()){
                case Constants.TODO:
                    basicListView.setText(item.getContents());
                    if (((TodoItem)item).isChecked()) basicListView.setPaintFlags(basicListView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    break;
                case Constants.NUMBERED:
                    sb.append(((NumberedItem)item).getPosition() + 1).append(" - ").append(item.getContents());
                    basicListView.setText(sb.toString());
                    break;
                case Constants.BOOK:
                    sb.append(((BookItem)item).getPosition() + 1).append(" - ").append(item.getContents());
                    basicListView.setText(sb.toString());
                    break;
                case Constants.EXPENSE_LIST:
                    // TODO: Some special things need to be here to show the expense preview
                    break;
                default:
                    sb.append(item.getContents());
                    basicListView.setText(sb.toString());
                    break;
            }


        }
    }

    public PreviewAdapter(baseList data, OnItemClickListener listener){
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        PreviewAdapter.ViewHolder viewHolder = null;
        Log.d(TAG, "Rv_active_Child.." + viewType);

        viewHolder = new PreviewAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).
                inflate(R.layout.basic_list_item, parent, false));
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BaseListItem currentItem = data.getList().get(position);
        holder.bind(currentItem, listener);
    }

    @Override
    public int getItemCount() {
        return data.getList().size();
    }

}
