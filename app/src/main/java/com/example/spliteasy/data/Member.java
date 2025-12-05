package com.example.spliteasy.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {@Index("bookId")})
public class Member {
    @PrimaryKey @NonNull
    public String id;
    public String bookId;
    public String name;

    public Member(@NonNull String id, String bookId, String name) {
        this.id = id; this.bookId = bookId; this.name = name;
    }
}
