package com.example.spliteasy.ui;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivitySettleBinding;
import com.example.spliteasy.util.Format;

import java.util.ArrayList;
import java.util.List;

public class SettleActivity extends AppCompatActivity {
    private ActivitySettleBinding vb; private Repository repo; private String bookId;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivitySettleBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        // ✅ 启用 ActionBar 返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settle Accounts"); // 可自定义标题
        }
        repo = new Repository(this);
        bookId = getIntent().getStringExtra("bookId");

        AsyncTask.execute(() -> {
            Repository.Pair pair = repo.settlement(bookId);
            List<String> nets = new ArrayList<>();
            for (Repository.Net n: pair.nets){
                nets.add(n.member.name + "：" + Format.centsToText(n.cents, "¥"));
            }
            List<String> transfers = new ArrayList<>();
            for (Repository.Transfer t: pair.transfers){
                transfers.add(t.from.name + " → " + t.to.name + " ：" + Format.centsToText(t.cents, "¥"));
            }
            runOnUiThread(() -> {
                vb.lvNets.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, nets));
                vb.lvTransfers.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, transfers));
            });
        });
    }
    // ✅ 处理点击返回箭头的事件
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // 直接关闭当前 Activity 返回上一个
        return true;
    }
}
