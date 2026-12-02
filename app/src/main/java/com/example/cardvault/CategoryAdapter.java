package com.example.cardvault;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom BaseAdapter for displaying card category summaries in a ListView
 * inside the Categories tab.
 */
public class CategoryAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<CategorySummary> categories = new ArrayList<>();

    public CategoryAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setCategories(List<CategorySummary> list) {
        categories.clear();
        if (list != null) {
            categories.addAll(list);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return categories.size();
    }

    @Override
    public CategorySummary getItem(int position) {
        return categories.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_category, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tvCategoryItemName);
            holder.tvSubtitle = convertView.findViewById(R.id.tvCategoryItemCount);
            holder.tvBadge = convertView.findViewById(R.id.tvCategoryBadgeCount);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        CategorySummary summary = getItem(position);
        holder.tvName.setText(summary.getCategoryName());
        int count = summary.getCardCount();
        holder.tvSubtitle.setText(count == 1 ? "1 saved card" : count + " saved cards");
        holder.tvBadge.setText(String.valueOf(count));

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvSubtitle;
        TextView tvBadge;
    }
}
