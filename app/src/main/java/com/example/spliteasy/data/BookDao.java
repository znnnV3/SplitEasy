package com.example.spliteasy.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BookDao {

    // Repository.listBooks() 会调用这个
    @Query("SELECT * FROM Book ORDER BY createdAt DESC")
    List<Book> list();

    // 新建账本、导入账本都会用到
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Book book);

    // 你现在没直接用到这个，但留着也无妨
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Book> books);

    // 删单个账本
    @Query("DELETE FROM Book WHERE id = :id")
    void deleteById(String id);

    // 删全部账本
    @Query("DELETE FROM Book")
    void deleteAll();
}
