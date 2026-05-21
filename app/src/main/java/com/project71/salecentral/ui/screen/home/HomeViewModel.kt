package com.project71.salecentral.ui.screen.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.usecase.GetAllSalesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    getAllSales: GetAllSalesUseCase,
) : ViewModel() {

    val homeScreenState: StateFlow<HomeScreenState> = getAllSales()
        .map { summary ->
            HomeScreenState(
                sales = summary.sales,
                totalSales = summary.total,
                isLoading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeScreenState(),
        )
}

@Immutable
data class HomeScreenState(
    val sales: List<Sale> = emptyList(),
    val totalSales: Double = 0.0,
    val isLoading: Boolean = true,
)