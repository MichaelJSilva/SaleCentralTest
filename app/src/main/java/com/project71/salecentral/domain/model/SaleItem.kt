package com.project71.salecentral.domain.model

data class SaleItem(
    val productName: String,
    val quantity: Int,
    val unitValue: Double,
    val totalValue: Double,
)