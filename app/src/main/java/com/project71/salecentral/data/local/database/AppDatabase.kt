package com.project71.salecentral.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.project71.salecentral.data.local.dao.SaleDAO
import com.project71.salecentral.data.local.entity.SaleEntity
import com.project71.salecentral.data.local.entity.SaleItemEntity

@Database(
    entities = [SaleEntity::class, SaleItemEntity::class],
    version = AppDatabase.VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun saleDao(): SaleDAO


    companion object {
        const val VERSION = 1
    }
}