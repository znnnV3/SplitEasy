package com.example.spliteasy.ui;

import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityExportBinding;
import com.example.spliteasy.util.Qr;

public class ExportActivity extends AppCompatActivity {
    private ActivityExportBinding vb; private Repository repo; private String bookId;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityExportBinding.inflate(getLayoutInflater());

        // ✅ 启用 ActionBar 返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("ExportQr"); // 可自定义标题
        }

        setContentView(vb.getRoot());
        repo = new Repository(this);
        bookId = getIntent().getStringExtra("bookId");

        AsyncTask.execute(() -> {
            try {
                String encoded = repo.exportBook(bookId);
                Bitmap bmp = Qr.makeQr(encoded, 1000);
                runOnUiThread(() -> vb.ivQr.setImageBitmap(bmp));
            } catch (Exception e) { e.printStackTrace(); }
        });
    }
    // ✅ 处理点击返回箭头的事件
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // 直接关闭当前 Activity 返回上一个
        return true;
    }
}
