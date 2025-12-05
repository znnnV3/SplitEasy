package com.example.spliteasy.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Book {
    @PrimaryKey @NonNull
    public String id;
    public String name;
    public String currency;
    public long createdAt;

    public Book(@NonNull String id, String name, String currency, long createdAt) {
        this.id = id; this.name = name; this.currency = currency; this.createdAt = createdAt;
    }
}
