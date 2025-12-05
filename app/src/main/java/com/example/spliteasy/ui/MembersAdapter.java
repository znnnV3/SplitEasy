package com.example.spliteasy.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spliteasy.R;
import com.example.spliteasy.data.Member;

import java.util.List;

public class MembersAdapter extends RecyclerView.Adapter<MembersAdapter.VH> {

    public interface OnDelete { void onDelete(Member m, int position); }

    private final List<Member> data;
    private final OnDelete onDelete;

    public MembersAdapter(List<Member> data, OnDelete onDelete) {
        this.data = data;
        this.onDelete = onDelete;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, btnDelete;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            btnDelete = itemView.findViewById(R.id.btnDeleteMember);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        Member m = data.get(i);
        h.tvName.setText(m.name != null ? m.name : m.id); // 按你的字段名调整
        h.btnDelete.setOnClickListener(v -> onDelete.onDelete(m, h.getBindingAdapterPosition()));
    }

    @Override public int getItemCount() { return data.size(); }
}
