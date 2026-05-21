package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.repository.SaleRepository

class InsertSaleUseCase(private val repository: SaleRepository) {

    suspend operator fun invoke(sale: Sale): Result<Long> = runCatching {
        repository.insertSale(sale)
    }
}