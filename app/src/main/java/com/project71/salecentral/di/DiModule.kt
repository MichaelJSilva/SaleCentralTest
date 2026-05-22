package com.project71.salecentral.di

import com.project71.salecentral.data.local.database.AppDatabase
import com.project71.salecentral.data.local.database.DataBaseProvider
import com.project71.salecentral.data.repository.SaleRepositoryImpl
import com.project71.salecentral.domain.repository.SaleRepository
import com.project71.salecentral.domain.usecase.DeleteSaleUseCase
import com.project71.salecentral.domain.usecase.GetAllSalesUseCase
import com.project71.salecentral.domain.usecase.GetSaleByIdUseCase
import com.project71.salecentral.domain.usecase.InsertSaleUseCase
import com.project71.salecentral.ui.screen.detail.OrderDetailViewModel
import com.project71.salecentral.ui.screen.home.HomeViewModel
import com.project71.salecentral.ui.screen.sale.NewSaleViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule = module {
    single { DataBaseProvider.createDatabase(androidContext()) }
    single { get<AppDatabase>().saleDao() }
    single { SaleRepositoryImpl(get()) } bind SaleRepository::class
}

val domainModule = module {
    factoryOf(::InsertSaleUseCase)
    factoryOf(::GetAllSalesUseCase)
    factoryOf(::GetSaleByIdUseCase)
    factoryOf(::DeleteSaleUseCase)
}

val presentationModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::NewSaleViewModel)
    viewModelOf(::OrderDetailViewModel)
}