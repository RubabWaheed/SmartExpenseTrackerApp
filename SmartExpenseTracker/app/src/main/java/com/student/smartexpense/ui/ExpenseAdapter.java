package com.student.smartexpense.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.student.smartexpense.R;
import com.student.smartexpense.data.Expense;
import com.student.smartexpense.logic.Money;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.Holder> {
    public interface Listener {
        void onOpen(Expense e);
        void onDelete(Expense e);
    }

    private final List<Expense> items = new ArrayList<>();
    private final Listener listener;

    public ExpenseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Expense> expenses) {
        items.clear();
        items.addAll(expenses);
        notifyDataSetChanged();
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false));
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        Expense e = items.get(position);
        holder.icon.setText(iconFor(e.category));
        holder.title.setText(e.title);
        holder.detail.setText(e.category + " • "
                + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(e.date))
                + (e.receiptPath != null ? " • Receipt" : ""));
        holder.amount.setText(Money.format(e.amountMinor));
        holder.itemView.setOnClickListener(v -> listener.onOpen(e));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onDelete(e);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Small emoji badge shown beside each expense. */
    private static String iconFor(String category) {
        if (category == null) return "\uD83D\uDCB0";
        switch (category) {
            case "Food": return "\uD83C\uDF54";
            case "Transport": return "\uD83D\uDE95";
            case "Shopping": return "\uD83D\uDECD";
            case "Bills": return "\uD83D\uDCA1";
            case "Health": return "\uD83D\uDC8A";
            case "Education": return "\uD83D\uDCDA";
            case "Entertainment": return "\uD83C\uDFAC";
            default: return "\uD83D\uDCB0";
        }
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView title;
        final TextView detail;
        final TextView amount;

        Holder(View view) {
            super(view);
            icon = view.findViewById(R.id.itemIcon);
            title = view.findViewById(R.id.itemTitle);
            detail = view.findViewById(R.id.itemDetail);
            amount = view.findViewById(R.id.itemAmount);
        }
    }
}
