package com.example.hastakalashop;

import androidx.room.ColumnInfo;

public class ItemCount {

    @ColumnInfo(name = "item")
    public String item;

    @ColumnInfo(name = "count")
    public int count;

    // ✅ REQUIRED constructor (important for Room)
    public ItemCount(String item, int count) {
        this.item = item;
        this.count = count;
    }
}