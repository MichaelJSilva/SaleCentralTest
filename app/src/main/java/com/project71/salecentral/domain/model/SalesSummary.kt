package com.project71.salecentral.domain.model

data class SalesSummary(
    val sales: List<Sale>,
    val total: Double,
)
