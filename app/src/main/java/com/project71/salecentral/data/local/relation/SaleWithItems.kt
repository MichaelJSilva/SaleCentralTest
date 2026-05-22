package com.project71.salecentral.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.project71.salecentral.data.local.entity.SaleEntity
import com.project71.salecentral.data.local.entity.SaleItemEntity

data class SaleWithItems(
    @Embedded val sale: SaleEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "saleId",
    )
    val items: List<SaleItemEntity>,
)