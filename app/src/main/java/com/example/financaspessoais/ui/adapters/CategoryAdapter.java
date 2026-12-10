package com.example.financaspessoais.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.financaspessoais.R;
import com.example.financaspessoais.model.Category;
import com.example.financaspessoais.util.ViewUtils;

import java.util.ArrayList;
import java.util.List;

/** Adapter da lista de categorias. */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface Listener {
        void onCategoryClick(Category category);

        void onCategoryDelete(Category category);
    }

    private final List<Category> items = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Category> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category c = items.get(position);
        ViewUtils.bindAvatar(holder.icon, c.getName(), c.getColor());
        holder.name.setText(c.getName());
        holder.usage.setText(holder.itemView.getContext()
                .getString(R.string.category_usage, c.getUsageCount()));
        holder.itemView.setOnClickListener(v -> listener.onCategoryClick(c));
        holder.delete.setOnClickListener(v -> listener.onCategoryDelete(c));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView name;
        final TextView usage;
        final ImageButton delete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.tv_icon);
            name = itemView.findViewById(R.id.tv_name);
            usage = itemView.findViewById(R.id.tv_usage);
            delete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
