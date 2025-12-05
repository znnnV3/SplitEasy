package com.example.spliteasy.data;

import android.content.Context;
import android.util.Base64;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Repository {
    private final AppDatabase db;
    private final Gson gson = new Gson();
    public Repository(Context ctx){ db = AppDatabase.get(ctx); }

    public String createSampleBook(){
        String bookId = UUID.randomUUID().toString();
        Book b = new Book(bookId, "Example ledger", "CNY", System.currentTimeMillis());
        db.bookDao().insert(b);
        Member a = new Member(UUID.randomUUID().toString(), bookId, "Alice");
        Member c = new Member(UUID.randomUUID().toString(), bookId, "Bob");
        db.memberDao().insert(a); db.memberDao().insert(c);
        List<Participant> ps = new ArrayList<>(); ps.add(new Participant(a.id,1f)); ps.add(new Participant(c.id,1f));
        Expense e = new Expense(UUID.randomUUID().toString(), bookId, a.id, 3600, "Dinner", "example", System.currentTimeMillis(), gson.toJson(ps));
        db.expenseDao().insert(e);
        return bookId;
    }

    public List<Book> listBooks(){ return db.bookDao().list(); }
    public List<Member> listMembers(String bookId){ return db.memberDao().listByBook(bookId); }
    public List<Expense> listExpenses(String bookId){ return db.expenseDao().listByBook(bookId); }
    public String addBook(String name, String currency){
        String id = UUID.randomUUID().toString();
        db.bookDao().insert(new Book(id, name, currency, System.currentTimeMillis()));
        return id;
    }

    public void deleteBook(String bookId) {
        db.runInTransaction(() -> {
            db.expenseDao().deleteByBook(bookId);
            db.memberDao().deleteByBook(bookId);
            db.bookDao().deleteById(bookId);
        });
    }
    public void addMember(String bookId, String name){
        db.memberDao().insert(new Member(UUID.randomUUID().toString(), bookId, name));
    }
    public void deleteMember(String memberId) {
        db.memberDao().deleteById(memberId);
    }
    public void addExpense(String bookId, String payerId, long amountCents, String category, String note, List<Participant> parts){
        Expense e = new Expense(UUID.randomUUID().toString(), bookId, payerId, amountCents, category, note, System.currentTimeMillis(), gson.toJson(parts));
        db.expenseDao().insert(e);
    }

    public void deleteExpense(String expenseId) {
        db.expenseDao().deleteById(expenseId);
    }

    public void clearAll() {
        db.runInTransaction(() -> {
            db.expenseDao().deleteAll();
            db.memberDao().deleteAll();
            db.bookDao().deleteAll();
        });
    }
    public static class Net { public Member member; public long cents; public Net(Member m,long c){member=m;cents=c;} }
    public static class Transfer { public Member from; public Member to; public long cents; public Transfer(Member f, Member t, long c){from=f;to=t;cents=c;} }

    public Pair settlement(String bookId){
        List<Member> members = listMembers(bookId);
        Map<String, Member> map = new HashMap<>();
        for (Member m: members) map.put(m.id, m);
        Map<String, Long> nets = new HashMap<>();
        for (Member m: members) nets.put(m.id, 0L);

        List<Expense> es = listExpenses(bookId);
        for (Expense e: es){
            nets.put(e.payerId, nets.get(e.payerId) + e.amountCents);
            Type type = new TypeToken<List<Participant>>(){}.getType();
            List<Participant> parts = gson.fromJson(e.participantsJson, type);
            float total = 0f; for(Participant p: parts) total += p.weight;
            for (Participant p: parts){
                long share = (long) Math.floor(e.amountCents * (p.weight / total));
                nets.put(p.memberId, nets.get(p.memberId) - share);
            }
        }
        List<Net> netList = new ArrayList<>();
        List<Member> debtorsM = new ArrayList<>(), creditorsM = new ArrayList<>();
        List<Long> debtorsA = new ArrayList<>(), creditorsA = new ArrayList<>();
        for (Member m: members){
            long c = nets.get(m.id);
            netList.add(new Net(m,c));
            if(c<0){ debtorsM.add(m); debtorsA.add(-c); }
            else if(c>0){ creditorsM.add(m); creditorsA.add(c); }
        }
        int i=0,j=0;
        List<Transfer> transfers = new ArrayList<>();
        while(i<debtorsM.size() && j<creditorsM.size()){
            long pay = Math.min(debtorsA.get(i), creditorsA.get(j));
            transfers.add(new Transfer(debtorsM.get(i), creditorsM.get(j), pay));
            debtorsA.set(i, debtorsA.get(i)-pay);
            creditorsA.set(j, creditorsA.get(j)-pay);
            if(debtorsA.get(i)==0) i++;
            if(creditorsA.get(j)==0) j++;
        }
        return new Pair(netList, transfers);
    }

    public static class Pair {
        public List<Net> nets; public List<Transfer> transfers;
        public Pair(List<Net> n, List<Transfer> t){ nets=n; transfers=t; }
    }

    public String exportBook(String bookId) throws IOException {
        Book book = null;
        for (Book b: listBooks()){ if(b.id.equals(bookId)){ book=b; break; } }
        if(book==null) return "";
        List<Member> ms = listMembers(bookId);
        List<Expense> es = listExpenses(bookId);
        Bundle bundle = new Bundle(book, ms, es);
        String json = gson.toJson(bundle);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        GZIPOutputStream gz = new GZIPOutputStream(bos);
        gz.write(json.getBytes()); gz.close();
        return Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
    }

    public void importMerge(String encoded) throws IOException {
        byte[] data = Base64.decode(encoded, Base64.NO_WRAP);
        GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(data));
        String json = readAll(gis);
        gis.close();
        Bundle b = gson.fromJson(json, Bundle.class);
        db.bookDao().insert(b.book);
        db.memberDao().insertAll(b.members);
        for (Expense e: b.expenses) db.expenseDao().insert(e);
    }

    private static String readAll(InputStream is) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        return bos.toString();
    }

    public static class Bundle {
        public Book book; public List<Member> members; public List<Expense> expenses;
        public Bundle(Book b, List<Member> m, List<Expense> e){book=b;members=m;expenses=e;}
    }
    // 添加此方法
    public Expense getExpense(String expenseId) {
        return db.expenseDao().findById(expenseId);
    }

    public void deleteMemberCascade(String bookId, String memberId) {
        db.runInTransaction(() -> {
            // 1) 清理该账本所有支出中的参与人与付款人
            List<Expense> exps = db.expenseDao().listByBook(bookId);
            for (Expense e : exps) {
                boolean changed = false;

                String newPayer = e.payerId;
                if (memberId != null && memberId.equals(e.payerId)) {
                    newPayer = null; // 置空付款人
                    changed = true;
                }

                String newJson = removeParticipantFromJson(e.participantsJson, memberId);
                if (!equalsStr(e.participantsJson, newJson)) {
                    changed = true;
                }

                if (changed) {
                    db.expenseDao().updatePayerAndParticipants(e.id, newPayer, newJson);
                }
            }

            // 2) 删除成员本身
            db.memberDao().deleteById(memberId);
        });
    }

    private boolean equalsStr(String a, String b) {
        return (a == null && b == null) || (a != null && a.equals(b));
    }

    // 从 JSON 数组字符串中移除 memberId 对应的参与人；解析失败则原样返回
    private String removeParticipantFromJson(String json, String memberId) {
        if (json == null || json.trim().isEmpty() || memberId == null) return json;
        try {
            JSONArray arr = new JSONArray(json);
            JSONArray out = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!memberId.equals(o.optString("memberId"))) {
                    out.put(o);
                }
            }
            return out.toString();
        } catch (JSONException ignore) {
            return json;
        }
}

}
