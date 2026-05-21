package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.model.SalesSummary
import com.project71.salecentral.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetAllSalesUseCase(private val repository: SaleRepository) {

    operator fun invoke(): Flow<SalesSummary> =
        repository.getAllSales().map { sales ->
            SalesSummary(
                sales = sales,
                total = sales.sumOf { it.totalValue },
            )
        }
}