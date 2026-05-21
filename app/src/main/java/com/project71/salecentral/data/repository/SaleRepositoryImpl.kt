package com.project71.salecentral.data.repository

import com.project71.salecentral.data.local.dao.SaleDAO
import com.project71.salecentral.data.local.mapper.toDomain
import com.project71.salecentral.data.local.mapper.toEntity
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SaleRepositoryImpl(private val dao: SaleDAO) : SaleRepository {

    override suspend fun insertSale(sale: Sale): Long {
        return dao.insert(sale.toEntity())
    }

    override fun getAllSales(): Flow<List<Sale>> {
        return dao.getAllSales().map { list -> list.map { it.toDomain() } }
    }
}