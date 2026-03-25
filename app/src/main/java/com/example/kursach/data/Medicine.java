package com.example.kursach.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "medicines")
public class Medicine {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String name;
    public String category;
    public String description;
    public String composition;
    public String form;
    public String indications;
    public String contraindications;
    public String dosage;
    public String sideEffects;
    public String price;
    public String storage;
    public String imageResName; // имя ресурса картинки

    public Medicine(@NonNull String name, String category, String description, String composition, String form, String indications, String contraindications, String dosage, String sideEffects, String price, String storage, String imageResName) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.composition = composition;
        this.form = form;
        this.indications = indications;
        this.contraindications = contraindications;
        this.dosage = dosage;
        this.sideEffects = sideEffects;
        this.price = price;
        this.storage = storage;
        this.imageResName = imageResName;
    }
}
