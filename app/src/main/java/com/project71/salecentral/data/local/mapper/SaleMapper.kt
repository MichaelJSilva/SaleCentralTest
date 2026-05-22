package com.project71.salecentral.data.local.mapper

import com.project71.salecentral.data.local.entity.SaleEntity
import com.project71.salecentral.data.local.entity.SaleItemEntity
import com.project71.salecentral.data.local.relation.SaleWithItems
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem

fun Sale.toEntity() = SaleEntity(
    id = id,
    customerName = customerName,
    totalValue = totalValue,
    createdAt = createdAt,
)

fun SaleItem.toEntity(saleId: Long = 0L) = SaleItemEntity(
    saleId = saleId,
    productName = productName,
    quantity = quantity,
    unitValue = unitValue,
    totalValue = totalValue,
)

fun SaleWithItems.toDomain() = Sale(
    id = sale.id,
    customerName = sale.customerName,
    items = items.map { it.toDomain() },
    totalValue = sale.totalValue,
    createdAt = sale.createdAt,
)

fun SaleItemEntity.toDomain() = SaleItem(
    productName = productName,
    quantity = quantity,
    unitValue = unitValue,
    totalValue = totalValue,
)