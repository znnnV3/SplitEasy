package com.example.spliteasy.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spliteasy.R;
import com.example.spliteasy.data.Expense;
import com.example.spliteasy.util.Format;

import java.util.List;

public class ExpensesAdapter extends RecyclerView.Adapter<ExpensesAdapter.VH> {

    public interface OnExpenseClick { void onClick(Expense e); }
    public interface OnExpenseDelete { void onDelete(Expense e); }

    private final List<Expense> data;
    private final OnExpenseClick onClick;
    private final OnExpenseDelete onDelete;

    public ExpensesAdapter(List<Expense> data, OnExpenseClick onClick, OnExpenseDelete onDelete) {
        this.data = data;
        this.onClick = onClick;
        this.onDelete = onDelete;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvNote, btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvNote = itemView.findViewById(R.id.tvNote);
            btnDelete = itemView.findViewById(R.id.btnDeleteExpense); // 你之前加的 X 按钮
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        Expense e = data.get(i);
        h.tvTitle.setText(e.category + " • " + Format.centsToText(e.amountCents, "¥"));
        h.tvNote.setText(e.note == null ? "" : e.note);

        h.itemView.setOnClickListener(v -> onClick.onClick(e));
        if (h.btnDelete != null) {
            h.btnDelete.setOnClickListener(v -> onDelete.onDelete(e));
        }
    }

    @Override public int getItemCount() { return data.size(); }
}
