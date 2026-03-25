package com.example.kursach.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "favorites")
public class Favorite {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int medicineId;
    public Favorite(int medicineId) {
        this.medicineId = medicineId;
    }
}
