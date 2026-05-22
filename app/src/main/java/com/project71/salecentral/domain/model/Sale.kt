package com.project71.salecentral.domain.model

data class Sale(
    val id: Long = 0,
    val customerName: String?,
    val items: List<SaleItem>,
    val totalValue: Double,
    val createdAt: Long = System.currentTimeMillis(),
)