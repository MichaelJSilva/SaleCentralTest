package com.project71.salecentral.ui.screen.detail

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.usecase.DeleteSaleUseCase
import com.project71.salecentral.domain.usecase.GetSaleByIdUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    private val saleId: Long,
    private val getSaleById: GetSaleByIdUseCase,
    private val deleteSale: DeleteSaleUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(OrderDetailState())
    val state: StateFlow<OrderDetailState> = _state.asStateFlow()

    private val _effects = Channel<OrderDetailEffect>(Channel.BUFFERED)
    val effects: Flow<OrderDetailEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val sale = getSaleById(saleId)
            _state.update { it.copy(sale = sale, isLoading = false) }
        }
    }

    fun onIntent(intent: OrderDetailIntent) {
        when (intent) {
            OrderDetailIntent.OnBackClick ->
                viewModelScope.launch { _effects.send(OrderDetailEffect.NavigateBack) }

            OrderDetailIntent.OnDeleteClick ->
                _state.update { it.copy(isConfirmingDelete = true) }

            OrderDetailIntent.OnDismissDelete ->
                _state.update { it.copy(isConfirmingDelete = false) }

            OrderDetailIntent.OnConfirmDelete -> {
                _state.update { it.copy(isConfirmingDelete = false) }
                viewModelScope.launch {
                    deleteSale(saleId)
                    _effects.send(OrderDetailEffect.NavigateBack)
                }
            }
        }
    }
}

@Immutable
data class OrderDetailState(
    val sale: Sale? = null,
    val isLoading: Boolean = true,
    val isConfirmingDelete: Boolean = false,
)

sealed interface OrderDetailIntent {
    data object OnBackClick : OrderDetailIntent
    data object OnDeleteClick : OrderDetailIntent
    data object OnConfirmDelete : OrderDetailIntent
    data object OnDismissDelete : OrderDetailIntent
}

sealed interface OrderDetailEffect {
    data object NavigateBack : OrderDetailEffect
}
