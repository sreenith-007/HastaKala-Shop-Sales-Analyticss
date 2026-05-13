package com.example.hastakalashop;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Sale {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String item;
    public String color;
    public long date; // 🔥 NEW

    public Sale(String item, String color, long date) {
        this.item = item;
        this.color = color;
        this.date = date;
    }
}