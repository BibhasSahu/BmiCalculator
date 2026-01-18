package com.example.bmicalculator;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bmi_records")
public class BMIRecord {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private double height;
    private double weight;
    private double bmi;
    private String category;
    private long timestamp;
    public BMIRecord(double height, double weight, double bmi, String category, long timestamp) {
        this.height = height;
        this.weight = weight;
        this.bmi = bmi;
        this.category = category;
        this.timestamp = timestamp;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public double getHeight() {
        return height;
    }
    public void setHeight(double height) {
        this.height = height;
    }
    public double getWeight() {
        return weight;
    }
    public void setWeight(double weight) {
        this.weight = weight;
    }
    public double getBmi() {
        return bmi;
    }
    public void setBmi(double bmi) {
        this.bmi = bmi;
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public long getTimestamp() {
        return timestamp;
    }
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}

