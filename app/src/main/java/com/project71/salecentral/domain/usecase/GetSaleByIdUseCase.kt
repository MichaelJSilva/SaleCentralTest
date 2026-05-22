package com.project71.salecentral.domain.usecase

import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.repository.SaleRepository

class GetSaleByIdUseCase(private val repository: SaleRepository) {

    suspend operator fun invoke(id: Long): Sale? = repository.getSaleById(id)
}