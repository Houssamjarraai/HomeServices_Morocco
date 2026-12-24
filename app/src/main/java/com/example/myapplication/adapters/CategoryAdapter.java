package com.example.myapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private final Context context;
    private final List<Category> categoryList;
    private final boolean isGrid;
    private final OnCategoryClickListener listener;

    public CategoryAdapter(Context context, List<Category> categoryList, boolean isGrid, OnCategoryClickListener listener) {
        this.context = context;
        this.categoryList = categoryList;
        this.isGrid = isGrid;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = isGrid ? R.layout.item_category_grid : R.layout.item_category_horizontal;
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category cat = categoryList.get(position);
        holder.tvName.setText(cat.getName());

        if (isGrid && holder.tvCount != null) {
            String text = cat.getServiceCount() + " Services";
            holder.tvCount.setText(text);
        }

        int iconRes = getIconDrawable(cat.getIconName());
        holder.imgIcon.setImageResource(iconRes);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(cat);
        });
    }

    @Override
    public int getItemCount() {
        return categoryList != null ? categoryList.size() : 0;
    }

    private int getIconDrawable(String iconName) {
        if (iconName == null) return R.drawable.ic_cat_maintenance;
        switch (iconName) {
            case "ic_cat_plumbing": return R.drawable.ic_cat_plumbing;
            case "ic_cat_electrical": return R.drawable.ic_cat_electrical;
            case "ic_cat_painting": return R.drawable.ic_cat_painting;
            case "ic_cat_carpentry": return R.drawable.ic_cat_carpentry;
            case "ic_cat_cleaning": return R.drawable.ic_cat_cleaning;
            case "ic_cat_ac": return R.drawable.ic_cat_ac;
            case "ic_cat_refrigeration": return R.drawable.ic_cat_refrigeration;
            case "ic_cat_appliance": return R.drawable.ic_cat_appliance;
            case "ic_cat_locksmith": return R.drawable.ic_cat_locksmith;
            case "ic_cat_gardening": return R.drawable.ic_cat_gardening;
            case "ic_cat_decoration": return R.drawable.ic_cat_decoration;
            case "ic_cat_tiling": return R.drawable.ic_cat_tiling;
            case "ic_cat_maintenance": return R.drawable.ic_cat_maintenance;
            case "ic_cat_moving": return R.drawable.ic_cat_moving;
            default: return R.drawable.ic_cat_maintenance;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView tvName, tvCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgCategoryIcon);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvCount = itemView.findViewById(R.id.tvServiceCount);
        }
    }
}
