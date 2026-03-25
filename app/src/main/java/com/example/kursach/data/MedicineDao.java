package com.example.kursach.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    List<Medicine> getAll();

    @Query("SELECT * FROM medicines WHERE id = :id")
    Medicine getById(int id);

    @Query("SELECT * FROM medicines WHERE name LIKE :query ORDER BY name ASC")
    List<Medicine> searchByName(String query);


    @Insert
    void insert(Medicine medicine);

    @Insert
    void insertAll(List<Medicine> medicines);

    @Update
    void update(Medicine medicine);

    @Delete
    void delete(Medicine medicine);

    @Query("DELETE FROM medicines")
    void deleteAll();
}
