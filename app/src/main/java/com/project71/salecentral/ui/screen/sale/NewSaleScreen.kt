package com.project71.salecentral.ui.screen.sale

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.screen.sale.components.CustomerField
import com.project71.salecentral.ui.screen.sale.components.EmptyItemsCard
import com.project71.salecentral.ui.screen.sale.components.OrderTotalBar
import com.project71.salecentral.ui.screen.sale.components.ProductSection
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun NewSaleScreen(
    viewModel: NewSaleViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                NewSaleEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    NewSaleScreenContent(
        state = state,
        onIntent = viewModel::handleIntent,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSaleScreenContent(
    state: NewSaleState,
    onIntent: (NewSaleScreenIntent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.new_sale_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.new_sale_back_description),
                        )
                    }
                },
            )
        },
        bottomBar = {
            OrderTotalBar(
                orderTotal = state.orderTotal,
                itemsCount = state.itemsCount,
                unitsCount = state.unitsCount,
                isSaveEnabled = state.isSaveEnabled,
                onIntent = onIntent,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.Screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.Section),
        ) {
            CustomerField(
                value = state.customerName,
                onValueChange = { onIntent(NewSaleScreenIntent.OnCustomerNameChange(it)) },
            )

            ProductSection(
                draft = state.productDraft,
                itemsInOrder = state.itemsCount,
                isAddItemEnabled = state.isAddItemEnabled,
                onIntent = onIntent,
            )

            if (state.items.isEmpty()) {
                EmptyItemsCard()
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.Item)) {
                    itemsIndexed(state.items) { index, item ->
                        SaleItemRow(
                            item = item,
                            index = index + 1,
                            onRemoveClick = { onIntent(NewSaleScreenIntent.OnRemoveItemClick(index)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SaleItemRow(
    item: SaleItem,
    index: Int,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.Item, vertical = Spacing.Item),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(modifier = Modifier.width(Spacing.Item))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(
                        R.string.new_sale_item_quantity_value_format,
                        item.quantity,
                        formatter.format(item.unitValue),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = formatter.format(item.totalValue),
                style = MaterialTheme.typography.titleMedium,
            )

            IconButton(onClick = onRemoveClick) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.new_sale_remove_item_description),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SaleItemRowPreview() {
    SalecentralTheme {
        SaleItemRow(
            item = SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
            index = 1,
            onRemoveClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NewSaleScreenPreview() {
    SalecentralTheme {
        NewSaleScreenContent(
            state = NewSaleState(),
            onIntent = {},
            onNavigateBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NewSaleScreenWithItemsPreview() {
    val items = listOf(
        SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
        SaleItem(productName = "Calça jeans", quantity = 1, unitValue = 189.9, totalValue = 189.9),
        SaleItem(productName = "Tênis esportivo", quantity = 1, unitValue = 299.0, totalValue = 299.0),
        SaleItem(productName = "Meia", quantity = 3, unitValue = 14.5, totalValue = 43.5),
        SaleItem(productName = "Boné", quantity = 1, unitValue = 59.9, totalValue = 59.9),
    )
    SalecentralTheme {
        NewSaleScreenContent(
            state = NewSaleState(
                customerName = "Maria Silva",
                items = items,
                orderTotal = items.sumOf { it.totalValue },
                itemsCount = items.size,
                unitsCount = items.sumOf { it.quantity },
                isSaveEnabled = true,
            ),
            onIntent = {},
            onNavigateBack = {},
        )
    }
}