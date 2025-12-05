package com.example.spliteasy.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ExpenseDao {

    // Repository.listExpenses(bookId) 会用这个
    @Query("SELECT * FROM Expense WHERE bookId = :bookId")
    List<Expense> listByBook(String bookId);

    // Repository.addExpense(...)、importMerge(...) 都用这个
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Expense expense);

    // 可选的批量插入
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Expense> expenses);

    @Query("DELETE FROM Expense WHERE id = :id")
    void deleteById(String id);

    @Query("DELETE FROM Expense WHERE bookId = :bookId")
    void deleteByBook(String bookId);

    @Query("DELETE FROM Expense")
    void deleteAll();

    // 添加此方法
    @Query("SELECT * FROM Expense WHERE id = :id")
    Expense findById(String id);

    @Query("UPDATE Expense SET payerId = :payerId, participantsJson = :participantsJson WHERE id = :id")
    void updatePayerAndParticipants(String id, String payerId, String participantsJson);

}
