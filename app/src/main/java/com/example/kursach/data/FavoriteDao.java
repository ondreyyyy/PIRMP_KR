package com.example.kursach.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    List<Favorite> getAll();

    @Query("SELECT * FROM favorites WHERE medicineId = :medicineId LIMIT 1")
    Favorite getByMedicineId(int medicineId);

    @Insert
    void insert(Favorite favorite);

    @Delete
    void delete(Favorite favorite);

    @Query("DELETE FROM favorites")
    void deleteAll();
}
