package com.project71.salecentral.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val quantity: Int,
    val unitValue: Double,
    val totalValue: Double,
    val createdAt: Long = System.currentTimeMillis(),
)