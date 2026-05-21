package com.project71.salecentral.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val description: String,
    val unitValueCents: Long,
    val createdAt: Long = System.currentTimeMillis(),
)
