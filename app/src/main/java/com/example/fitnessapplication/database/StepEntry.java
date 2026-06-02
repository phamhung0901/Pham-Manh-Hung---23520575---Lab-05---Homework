package com.example.fitnessapplication.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "steps")
public class StepEntry {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private long timestamp;
    private int stepCount;
    private double calories;
    private int points;

    public StepEntry(long timestamp, int stepCount, double calories, int points) {
        this.timestamp = timestamp;
        this.stepCount = stepCount;
        this.calories = calories;
        this.points = points;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public long getTimestamp() { return timestamp; }
    public int getStepCount() { return stepCount; }
    public double getCalories() { return calories; }
    public int getPoints() { return points; }
}
