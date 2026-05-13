package com.example.hastakalashop;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SaleDao {

    @Insert
    void insert(Sale sale);

    @Query("SELECT item, COUNT(*) as count FROM Sale GROUP BY item")
    List<ItemCount> getItemSalesCount();

    @Query("SELECT COUNT(*) FROM Sale")
    int getTotalSalesCount();

    // 🔥 TOP SELLING ITEM
    @Query("SELECT item, COUNT(*) as count FROM Sale GROUP BY item ORDER BY count DESC LIMIT 1")
    ItemCount getTopItem();

    // 🔥 TODAY SALES
    @Query("SELECT COUNT(*) FROM Sale WHERE date >= :startOfDay")
    int getTodaySales(long startOfDay);
}