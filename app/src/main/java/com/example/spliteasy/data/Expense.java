package com.example.spliteasy.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(indices = {@Index("bookId"), @Index("payerId")})
public class Expense {
    @PrimaryKey @NonNull
    public String id;
    public String bookId;
    public String payerId;
    public long amountCents;
    public String category;
    public String note;
    public long createdAt;
    public String participantsJson; // JSON of List<Participant>

    public Expense(@NonNull String id, String bookId, String payerId, long amountCents,
                   String category, String note, long createdAt, String participantsJson) {
        this.id = id; this.bookId = bookId; this.payerId = payerId; this.amountCents = amountCents;
        this.category = category; this.note = note; this.createdAt = createdAt; this.participantsJson = participantsJson;
    }
}
