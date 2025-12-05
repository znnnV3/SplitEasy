package com.example.spliteasy.ui;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spliteasy.data.Expense;
import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityBookHomeBinding;

import java.util.ArrayList;
import java.util.List;

public class BookHomeActivity extends AppCompatActivity {
    private ActivityBookHomeBinding vb; private Repository repo; private String bookId;
    private ExpensesAdapter adapter; private final List<Expense> expenses = new ArrayList<>();

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityBookHomeBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("AccountDetail");
        }

        repo = new Repository(this);
        bookId = getIntent().getStringExtra("bookId");

        adapter = new ExpensesAdapter(
                expenses,
                e -> { // 点击条目 → 进入详情
                    Intent it = new Intent(this, ExpenseDetailActivity.class);
                    it.putExtra("expenseId", e.id);
                    it.putExtra("bookId", bookId);
                    startActivity(it);
                },
                e -> { // 点击删除
                    AsyncTask.execute(() -> {
                        repo.deleteExpense(e.id);
                        runOnUiThread(this::load);
                    });
                }
        );
        vb.rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        vb.rvExpenses.setAdapter(adapter);

        vb.btnMembers.setOnClickListener(v -> {
            Intent it = new Intent(this, MembersActivity.class);
            it.putExtra("bookId", bookId);
            startActivity(it);
        });
        vb.btnAdd.setOnClickListener(v -> {
            Intent it = new Intent(this, AddExpenseActivity.class);
            it.putExtra("bookId", bookId);
            startActivity(it);
        });
        vb.btnSettle.setOnClickListener(v -> {
            Intent it = new Intent(this, SettleActivity.class);
            it.putExtra("bookId", bookId);
            startActivity(it);
        });
        vb.btnExport.setOnClickListener(v -> {
            Intent it = new Intent(this, ExportActivity.class);
            it.putExtra("bookId", bookId);
            startActivity(it);
        });

        load();
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onResume() { super.onResume(); load(); }

    private void load(){
        AsyncTask.execute(() -> {
            List<Expense> list = repo.listExpenses(bookId);
            runOnUiThread(() -> {
                expenses.clear();
                expenses.addAll(list);
                adapter.notifyDataSetChanged();
            });
        });
    }
}
