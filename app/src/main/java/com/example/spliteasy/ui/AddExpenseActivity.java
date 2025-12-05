package com.example.spliteasy.ui;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spliteasy.data.Member;
import com.example.spliteasy.data.Participant;
import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityAddExpenseBinding;
import com.example.spliteasy.util.Format;

import java.util.ArrayList;
import java.util.List;

public class AddExpenseActivity extends AppCompatActivity {
    private ActivityAddExpenseBinding vb; private Repository repo; private String bookId;
    private final List<Member> members = new ArrayList<>();

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityAddExpenseBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        // ✅ 启用 ActionBar 返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Expense"); // 可自定义标题
        }

        repo = new Repository(this);
        bookId = getIntent().getStringExtra("bookId");

        loadMembers();

        vb.btnSave.setOnClickListener(v -> {
            String amountTxt = vb.etAmount.getText().toString().trim();
            if(amountTxt.isEmpty()) return;
            long cents = Format.parseAmountToCents(amountTxt);
            String category = vb.etCategory.getText().toString().trim();
            String note = vb.etNote.getText().toString().trim();
            int payerPos = vb.spPayer.getSelectedItemPosition();
            if(payerPos<0 || payerPos>=members.size()) return;
            String payerId = members.get(payerPos).id;

            List<Participant> parts = new ArrayList<>();
            for (int i=0;i<members.size();i++){
                if (vb.lvParticipants.isItemChecked(i)){
                    parts.add(new Participant(members.get(i).id, 1f));
                }
            }
            if(parts.isEmpty()) return;
            AsyncTask.execute(() -> {
                repo.addExpense(bookId, payerId, cents, category, note, parts);
                finish();
            });
        });
    }
    private void loadMembers(){
        AsyncTask.execute(() -> {
            List<Member> ms = repo.listMembers(bookId);
            runOnUiThread(() -> {
                members.clear(); members.addAll(ms);
                List<String> names = new ArrayList<>();
                for (Member m: members) names.add(m.name);
                vb.spPayer.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
                vb.lvParticipants.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, names));
                for (int i=0;i<names.size();i++) vb.lvParticipants.setItemChecked(i, true);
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
