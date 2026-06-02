package com.example.fitnessapplication.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface StepDao {
    @Insert
    void insert(StepEntry stepEntry);

    @Query("SELECT * FROM steps ORDER BY timestamp DESC")
    List<StepEntry> getAllSteps();

    @Query("SELECT SUM(stepCount) FROM steps")
    int getTotalSteps();

    @Query("SELECT SUM(calories) FROM steps")
    double getTotalCalories();

    @Query("SELECT SUM(points) FROM steps")
    int getTotalPoints();
}
