package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.repository.SaleRepository

class DeleteSaleUseCase(private val repository: SaleRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteSale(id)
}
