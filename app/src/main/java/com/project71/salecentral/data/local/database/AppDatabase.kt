package com.project71.salecentral.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.project71.salecentral.data.local.dao.SaleDAO
import com.project71.salecentral.data.local.entity.ProductEntity
import com.project71.salecentral.data.local.entity.SaleEntity
import com.project71.salecentral.data.local.entity.SaleProductEntity

@Database(
    entities = [SaleEntity::class, ProductEntity::class, SaleProductEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun saleDao(): SaleDAO
}