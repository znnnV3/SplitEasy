package com.example.spliteasy.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MemberDao {

    // Repository.listMembers(bookId) 会用这个
    @Query("SELECT * FROM Member WHERE bookId = :bookId")
    List<Member> listByBook(String bookId);

    // Repository.addMember(...) 用这个
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Member member);

    // Repository.importMerge(...) 里有 db.memberDao().insertAll(b.members);
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Member> members);

    // 下面这俩不是必须，留着方便以后删成员用
    @Query("DELETE FROM Member WHERE id = :id")
    void deleteById(String id);

    @Query("DELETE FROM Member WHERE bookId = :bookId")
    void deleteByBook(String bookId);

    @Query("DELETE FROM Member")
    void deleteAll();
}
