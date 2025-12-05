package com.example.spliteasy.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spliteasy.R;
import com.example.spliteasy.data.Book;

import java.util.List;

public class BooksAdapter extends RecyclerView.Adapter<BooksAdapter.VH> {

    public interface OnBookClick {
        void onClick(Book b);
    }

    public interface OnBookDelete {
        void onDelete(Book b);
    }

    private final List<Book> list;
    private final OnBookClick onClick;
    private final OnBookDelete onDelete;

    public BooksAdapter(List<Book> list, OnBookClick onClick, OnBookDelete onDelete) {
        this.list = list;
        this.onClick = onClick;
        this.onDelete = onDelete;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Book b = list.get(i);
        h.tvName.setText(b.name);
        h.tvCurrency.setText(b.currency);

        h.itemView.setOnClickListener(v -> onClick.onClick(b));
        h.btnDelete.setOnClickListener(v -> onDelete.onDelete(b));
    }

    @Override public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvCurrency, btnDelete;
        VH(View v){
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvCurrency = v.findViewById(R.id.tvCurrency);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
