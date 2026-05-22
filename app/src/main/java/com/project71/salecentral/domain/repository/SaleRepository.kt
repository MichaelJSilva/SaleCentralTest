package com.project71.salecentral.domain.repository

import com.project71.salecentral.domain.model.Sale
import kotlinx.coroutines.flow.Flow

interface SaleRepository {
    suspend fun insertSale(sale: Sale): Long
    fun getAllSales(): Flow<List<Sale>>
    suspend fun getSaleById(id: Long): Sale?
    suspend fun deleteSale(id: Long)
}