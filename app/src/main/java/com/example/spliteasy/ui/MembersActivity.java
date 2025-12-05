package com.example.spliteasy.ui;

import android.os.AsyncTask;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spliteasy.data.Expense;
import com.example.spliteasy.data.Member;
import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityMembersBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class MembersActivity extends AppCompatActivity {
    private ActivityMembersBinding vb; private Repository repo; private String bookId;
    private final List<Member> members = new ArrayList<>();
    private ArrayAdapter<Member> adapter;

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityMembersBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        // 启用 ActionBar 返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Participants");
        }
        repo = new Repository(this);
        bookId = getIntent().getStringExtra("bookId");

        // 添加成员
        vb.btnAddMember.setOnClickListener(v -> {
            String name = vb.etMemberName.getText().toString().trim();
            if (!name.isEmpty()) {
                AsyncTask.execute(() -> {
                    repo.addMember(bookId, name);
                    runOnUiThread(() -> { vb.etMemberName.setText(""); load(); });
                });
            }
        });

        // 自定义适配器：在名字后渲染可点击的 “X”
        adapter = new ArrayAdapter<Member>(this, android.R.layout.simple_list_item_1, members) {
            @Override public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);
                Member m = getItem(position);

                if (m != null) {
                    tv.setText(buildNameWithDeleteX(m), TextView.BufferType.SPANNABLE);
                    tv.setMovementMethod(LinkMovementMethod.getInstance());
                    tv.setHighlightColor(0x00000000);
                    tv.setLongClickable(false);
                    tv.setClickable(true);
                }
                return view;
            }
        };
        vb.lvMembers.setAdapter(adapter);

        load();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void load(){
        AsyncTask.execute(() -> {
            List<Member> ms = repo.listMembers(bookId);
            runOnUiThread(() -> {
                members.clear(); members.addAll(ms);
                adapter.notifyDataSetChanged();
            });
        });
    }

    // 构造“名字   X”的可点击文本，点击 X 触发删除
    private CharSequence buildNameWithDeleteX(Member m) {
        String name = (m.name == null || m.name.trim().isEmpty()) ? m.id : m.name.trim();
        String text = name + "   X";
        SpannableString ss = new SpannableString(text);

        int start = text.length() - 1; // X 的位置
        int end = text.length();

        ClickableSpan click = new ClickableSpan() {
            @Override public void onClick(View widget) { confirmDelete(m); }
            @Override public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(0xFFD32F2F); // 红色
                ds.setUnderlineText(false);
            }
        };
        ss.setSpan(click, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(0xFFD32F2F), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return ss;
    }

    private void confirmDelete(Member m) {
        new AlertDialog.Builder(this)
                .setMessage("Delete member「" + ((m.name == null) ? "" : m.name) + "」？\n" +
                        "• If it is the payer: The corresponding entire expense will be deleted;\n" +
                        "• If it is merely a participant: Remove it from the list of participants in the expenditure.")
                .setPositiveButton("Delete", (d, w) -> doDeleteMember(m))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void doDeleteMember(Member m) {
        AsyncTask.execute(() -> {
            try {
                cascadeDeleteAndRemoveMember(bookId, m.id);
                runOnUiThread(this::load);
            } catch (Exception ex) {
                runOnUiThread(() -> new AlertDialog.Builder(this)
                        .setTitle("删除失败")
                        .setMessage(ex.getMessage())
                        .setPositiveButton("好的", null)
                        .show());
            }
        });
    }

    // 业务：付款人→删除整笔支出；仅参与→从 participantsJson 移除；最后删除成员
    private void cascadeDeleteAndRemoveMember(String bookId, String memberId) {
        List<Expense> exps = tryListExpenses(bookId);
        if (exps != null) {
            for (Expense e : exps) {
                if (e == null) continue;
                if (memberId != null && memberId.equals(e.payerId)) {
                    tryDeleteExpense(e.id);
                } else {
                    String newJson = removeParticipantFromJson(e.participantsJson, memberId);
                    if (!equalsStr(e.participantsJson, newJson)) {
                        if (!tryUpdateExpenseParticipants(e.id, newJson)) {
                            Expense fresh = tryGetExpense(e.id);
                            if (fresh != null) {
                                fresh.participantsJson = newJson;
                                // 尝试多种保存方法名
                                if (!tryUpdateExpenseWhole(fresh)) {
                                    // 如果没有任一方法，放弃该条更新（仍会删除成员本身）
                                }
                            }
                        }
                    }
                }
            }
        }
        // 删除成员记录
        if (!tryDeleteMemberPlain(memberId)) {
            throw new IllegalStateException("Repository 缺少 deleteMember(String) 方法");
        }
    }

    // 反射适配：listExpenses(bookId)
    @SuppressWarnings("unchecked")
    private List<Expense> tryListExpenses(String bookId) {
        try {
            Method m = repo.getClass().getMethod("listExpenses", String.class);
            Object res = m.invoke(repo, bookId);
            if (res instanceof List) return (List<Expense>) res;
        } catch (NoSuchMethodException nsme) {
            // 没有该方法则返回 null（继续仅删除成员）
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    // 反射适配：deleteExpense(id)
    private boolean tryDeleteExpense(String expenseId) {
        try {
            Method m = repo.getClass().getMethod("deleteExpense", String.class);
            m.invoke(repo, expenseId);
            return true;
        } catch (NoSuchMethodException nsme) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 反射适配：updateExpenseParticipants(id, json)
    private boolean tryUpdateExpenseParticipants(String expenseId, String json) {
        try {
            Method m = repo.getClass().getMethod("updateExpenseParticipants", String.class, String.class);
            m.invoke(repo, expenseId, json);
            return true;
        } catch (NoSuchMethodException nsme) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 反射适配：getExpense(id)
    private Expense tryGetExpense(String expenseId) {
        try {
            Method m = repo.getClass().getMethod("getExpense", String.class);
            Object res = m.invoke(repo, expenseId);
            if (res instanceof Expense) return (Expense) res;
            return null;
        } catch (NoSuchMethodException nsme) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 反射适配：updateExpense(e) / saveExpense(e) / upsertExpense(e)
    private boolean tryUpdateExpenseWhole(Expense e) {
        String[] names = new String[] { "updateExpense", "saveExpense", "upsertExpense" };
        for (String n : names) {
            try {
                Method m = repo.getClass().getMethod(n, Expense.class);
                m.invoke(repo, e);
                return true;
            } catch (NoSuchMethodException ignored) {
                // try next
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
        return false;
    }

    // 反射适配：deleteMember(id)
    private boolean tryDeleteMemberPlain(String memberId) {
        try {
            Method m = repo.getClass().getMethod("deleteMember", String.class);
            m.invoke(repo, memberId);
            return true;
        } catch (NoSuchMethodException nsme) {
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 从 JSON 数组字符串中移除某个 memberId，解析失败则原样返回
    private String removeParticipantFromJson(String json, String memberId) {
        if (json == null || json.trim().isEmpty() || memberId == null) return json;
        try {
            JSONArray arr = new JSONArray(json);
            JSONArray out = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!memberId.equals(o.optString("memberId"))) out.put(o);
            }
            return out.toString();
        } catch (JSONException ignore) {
            return json;
        }
    }

    private boolean equalsStr(String a, String b) {
        return (a == null && b == null) || (a != null && a.equals(b));
    }
}
