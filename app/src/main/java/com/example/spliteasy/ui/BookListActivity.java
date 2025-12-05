package com.example.spliteasy.ui;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spliteasy.data.Book;
import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityBookListBinding;

import java.util.ArrayList;
import java.util.List;

public class BookListActivity extends AppCompatActivity {

    private ActivityBookListBinding vb;
    private Repository repo;
    private final List<Book> books = new ArrayList<>();
    private BooksAdapter adapter;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityBookListBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());
        repo = new Repository(this);

        adapter = new BooksAdapter(
                books,
                b -> {   // 点击 item → 打开账本
                    Intent it = new Intent(this, BookHomeActivity.class);
                    it.putExtra("bookId", b.id);
                    startActivity(it);
                },
                b -> {   // 点击删除叉号
                    repo.deleteBook(b.id);   // 删账本、成员、支出
                    loadBooks();             // 刷新列表
                }
        );

        vb.rvBooks.setLayoutManager(new LinearLayoutManager(this));
        vb.rvBooks.setAdapter(adapter);

        vb.btnCreate.setOnClickListener(v -> {
            String name = vb.etBookName.getText().toString().trim();
            String cur = vb.etCurrency.getText().toString().trim();
            if(name.isEmpty()) name = "New Ledger";
            if(cur.isEmpty()) cur = "CNY";
            repo.addBook(name, cur);
            loadBooks();
            vb.etBookName.setText("");
        });

        vb.btnImport.setOnClickListener(v -> startActivity(new Intent(this, ImportActivity.class)));
        loadBooks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 返回到此页面（例如导入完成返回）时刷新列表
        loadBooks();
    }

    private void loadBooks(){
        AsyncTask.execute(() -> {
            List<Book> list = repo.listBooks();
            if(list.isEmpty()){
                repo.createSampleBook();
                list = repo.listBooks();
            }
            List<Book> finalList = list;
            runOnUiThread(() -> {
                books.clear();
                books.addAll(finalList);
                adapter.notifyDataSetChanged();
            });
        });
    }
}
