package com.project71.salecentral.ui.screen.sale

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.domain.usecase.InsertSaleUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class NewSaleViewModel(
    private val insertSale: InsertSaleUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NewSaleState())
    val state: StateFlow<NewSaleState> = _state.asStateFlow()

    private val _effects = Channel<NewSaleEffect>(Channel.BUFFERED)
    val effects: Flow<NewSaleEffect> = _effects.receiveAsFlow()

    fun handleIntent(intent: NewSaleScreenIntent) {
        when (intent) {
            is NewSaleScreenIntent.OnCustomerNameChange ->
                _state.update { it.copy(customerName = intent.value).recalculateValues() }

            is NewSaleScreenIntent.OnProductNameChange ->
                _state.update {
                    it.copy(productDraft = it.productDraft.copy(name = intent.value)).recalculateValues()
                }

            is NewSaleScreenIntent.OnQuantityChange ->
                _state.update {
                    it.copy(productDraft = it.productDraft.copy(quantity = intent.value)).recalculateValues()
                }

            is NewSaleScreenIntent.OnUnitValueChange ->
                _state.update {
                    it.copy(productDraft = it.productDraft.copy(unitValue = intent.value)).recalculateValues()
                }

            NewSaleScreenIntent.OnAddItemClick ->
                _state.update { current ->
                    val item = current.productDraft.toSaleItem() ?: return@update current
                    current.copy(
                        productDraft = ProductDraft(),
                        items = current.items + item,
                    ).recalculateValues()
                }

            is NewSaleScreenIntent.OnRemoveItemClick ->
                _state.update { current ->
                    val newItems = current.items.toMutableList().also { it.removeAt(intent.index) }
                    current.copy(items = newItems).recalculateValues()
                }

            NewSaleScreenIntent.OnCancelClick ->
                viewModelScope.launch { _effects.send(NewSaleEffect.NavigateBack) }

            NewSaleScreenIntent.OnSaveClick -> {
                val current = _state.value
                if (!current.isSaveEnabled || current.isSaving) return
                _state.update { it.copy(isSaving = true) }
                viewModelScope.launch {
                    insertSale(current.toSale())
                        .onSuccess { _effects.send(NewSaleEffect.NavigateBack) }
                        .onFailure { throwable ->
                            Timber.e(throwable, "Failed to insert sale")
                            _effects.send(NewSaleEffect.ShowError(R.string.new_sale_save_error))
                        }
                    _state.update { it.copy(isSaving = false) }
                }
            }
        }
    }
}

sealed interface NewSaleEffect {
    data object NavigateBack : NewSaleEffect
    data class ShowError(@StringRes val messageRes: Int) : NewSaleEffect
}

sealed class NewSaleScreenIntent {
    data class OnCustomerNameChange(val value: String) : NewSaleScreenIntent()
    data class OnProductNameChange(val value: String) : NewSaleScreenIntent()
    data class OnQuantityChange(val value: String) : NewSaleScreenIntent()
    data class OnUnitValueChange(val value: String) : NewSaleScreenIntent()
    data object OnAddItemClick : NewSaleScreenIntent()
    data class OnRemoveItemClick(val index: Int) : NewSaleScreenIntent()
    data object OnCancelClick : NewSaleScreenIntent()
    data object OnSaveClick : NewSaleScreenIntent()
}

@Immutable
data class NewSaleState(
    val customerName: String = "",
    val productDraft: ProductDraft = ProductDraft(),
    val items: List<SaleItem> = emptyList(),
    val orderTotal: Double = 0.0,
    val itemsCount: Int = 0,
    val unitsCount: Int = 0,
    val isAddItemEnabled: Boolean = false,
    val isSaveEnabled: Boolean = false,
    val isSaving: Boolean = false,
)

@Immutable
data class ProductDraft(
    val name: String = "",
    val quantity: String = "1",
    val unitValue: String = "",
    val itemTotal: Double = 0.0,
)

private fun NewSaleState.recalculateValues(): NewSaleState {
    val draft = productDraft.recalculateTotal()
    return copy(
        productDraft = draft,
        orderTotal = items.sumOf { it.totalValue },
        itemsCount = items.size,
        unitsCount = items.sumOf { it.quantity },
        isAddItemEnabled = draft.canAdd(),
        isSaveEnabled = items.isNotEmpty(),
    )
}

private fun ProductDraft.recalculateTotal(): ProductDraft {
    val q = quantity.toIntOrNull() ?: 0
    val v = unitValue.toDoubleOrNull() ?: 0.0
    return copy(itemTotal = q * v)
}

private fun ProductDraft.canAdd(): Boolean {
    val q = quantity.toIntOrNull() ?: return false
    val v = unitValue.toDoubleOrNull() ?: return false
    return name.isNotBlank() && q > 0 && v > 0.0
}

private fun ProductDraft.toSaleItem(): SaleItem? {
    val q = quantity.toIntOrNull() ?: return null
    val v = unitValue.toDoubleOrNull() ?: return null
    if (name.isBlank() || q <= 0 || v <= 0.0) return null
    return SaleItem(productName = name.trim(), quantity = q, unitValue = v, totalValue = q * v)
}

private fun NewSaleState.toSale(): Sale = Sale(
    customerName = customerName.trim().takeIf { it.isNotBlank() },
    items = items,
    totalValue = orderTotal,
)