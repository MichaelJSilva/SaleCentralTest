package com.project71.salecentral.data.local.mapper

import com.project71.salecentral.data.local.entity.SaleEntity
import com.project71.salecentral.domain.model.Sale

fun Sale.toEntity() = SaleEntity(
    productName = productName,
    quantity = quantity,
    unitValue = unitValue,
    totalValue = totalValue,
)

fun SaleEntity.toDomain() = Sale(
    productName = productName,
    quantity = quantity,
    unitValue = unitValue,
    totalValue = totalValue,
)