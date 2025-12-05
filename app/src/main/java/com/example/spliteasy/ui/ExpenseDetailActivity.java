package com.example.spliteasy.ui;

import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spliteasy.data.Expense;
import com.example.spliteasy.data.Member;
import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityExpenseDetailBinding;
import com.example.spliteasy.util.Format;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseDetailActivity extends AppCompatActivity {

    private ActivityExpenseDetailBinding vb;
    private Repository repo;
    private String expenseId;
    private String bookId;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityExpenseDetailBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Expense Detail");
        }

        repo = new Repository(this);
        expenseId = getIntent().getStringExtra("expenseId");
        bookId = getIntent().getStringExtra("bookId");

        load();
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }

    private void load() {
        AsyncTask.execute(() -> {
            Expense e = repo.getExpense(expenseId);
            // 取该账本的成员，建立 id->Member 的映射
            List<Member> ms = repo.listMembers(bookId); // 如方法名不同，请用你的实际方法
            Map<String, Member> memberMap = new HashMap<>();
            if (ms != null) for (Member m : ms) memberMap.put(m.id, m);

            runOnUiThread(() -> {
                if (e == null) { finish(); return; }
                vb.tvCategory.setText(e.category);
                vb.tvAmount.setText(Format.centsToText(e.amountCents, "¥"));
                vb.tvNote.setText(e.note == null ? "" : e.note);

                // 显示“支出人”名字
                vb.tvPayer.setText(nameById(e.payerId, memberMap));
                // 显示参与人列表：张三(1), 李四(1)
                vb.tvParticipants.setText(formatParticipants(e.participantsJson, memberMap));
            });
        });
    }

    // 根据 id 返回成员名；没有匹配时退回 id
    private String nameById(String memberId, Map<String, Member> map) {
        if (memberId == null) return "";
        Member m = map.get(memberId);
        if (m == null) return memberId;
        // 如果你的 Member 字段不是 name（比如 nickname/displayName），把下面这行改成实际字段
        return m.name != null ? m.name : memberId;
    }

    // 解析 JSON，按 “名字(权重)” 拼接
    private String formatParticipants(String json, Map<String, Member> map) {
        if (json == null || json.trim().isEmpty()) return "";
        try {
            JSONArray arr = new JSONArray(json);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String id = o.optString("memberId");
                String name = nameById(id, map);
                if (sb.length() > 0) sb.append(", ");
                sb.append(name);
            }
            return sb.toString();
        } catch (JSONException ex) {
            // 解析失败时退回原串，便于排查
            return json;
        }
    }

    private String trimZeros(double d) {
        if (Math.abs(d - Math.round(d)) < 1e-9) return String.valueOf((long) Math.round(d));
        return new DecimalFormat("#.##").format(d);
    }
}
