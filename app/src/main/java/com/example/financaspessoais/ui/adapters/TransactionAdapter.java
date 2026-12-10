package com.example.financaspessoais.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.financaspessoais.R;
import com.example.financaspessoais.model.Transaction;
import com.example.financaspessoais.util.Formatters;
import com.example.financaspessoais.util.ViewUtils;

import java.util.ArrayList;
import java.util.List;

/** Adapter da lista de transações da tela principal. */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface Listener {
        void onTransactionClick(Transaction transaction);

        void onTransactionLongClick(Transaction transaction);
    }

    private final List<Transaction> items = new ArrayList<>();
    private final Listener listener;

    public TransactionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Transaction> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = items.get(position);

        ViewUtils.bindAvatar(holder.icon, t.getCategoryName(), t.getCategoryColor());
        holder.description.setText(t.getDescription());
        holder.subtitle.setText(t.getCategoryName() + " • " + Formatters.isoToBr(t.getDate()));

        boolean income = t.isIncome();
        holder.amount.setText((income ? "+ " : "- ") + Formatters.money(t.getAmountCents()));
        holder.amount.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                income ? R.color.income : R.color.expense));

        holder.itemView.setOnClickListener(v -> listener.onTransactionClick(t));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onTransactionLongClick(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView description;
        final TextView subtitle;
        final TextView amount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.tv_icon);
            description = itemView.findViewById(R.id.tv_description);
            subtitle = itemView.findViewById(R.id.tv_subtitle);
            amount = itemView.findViewById(R.id.tv_amount);
        }
    }
}
