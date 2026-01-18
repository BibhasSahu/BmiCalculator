package com.example.bmicalculator;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface BMIDao {
    @Insert
    void insert(BMIRecord record);
    @Delete
    void delete(BMIRecord record);
    @Query("SELECT * FROM bmi_records ORDER BY timestamp DESC")
    List<BMIRecord> getAllRecords();
    @Query("DELETE FROM bmi_records")
    void deleteAllRecords();
}
