package com.project71.salecentral.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.project71.salecentral.data.local.entity.SaleEntity

@Dao
interface SaleDAO {

    @Insert
    suspend fun insert(sale: SaleEntity): Long

    @Query("SELECT * FROM sales")
    suspend fun getAllSales() : List<SaleEntity>

}