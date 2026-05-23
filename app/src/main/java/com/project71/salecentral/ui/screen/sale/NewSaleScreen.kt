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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
    val snackbarHostState = remember { SnackbarHostState() }
    val retryActionLabel = stringResource(R.string.new_sale_retry_action)
    val resources = LocalContext.current.resources

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                NewSaleEffect.NavigateBack -> onNavigateBack()
                is NewSaleEffect.ShowError -> {
                    val result = snackbarHostState.showSnackbar(
                        message = resources.getString(effect.messageRes),
                        actionLabel = retryActionLabel,
                        withDismissAction = true,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.handleIntent(NewSaleScreenIntent.OnSaveClick)
                    }
                }
            }
        }
    }

    NewSaleScreenContent(
        state = state,
        onIntent = viewModel::handleIntent,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSaleScreenContent(
    modifier: Modifier = Modifier,
    state: NewSaleState,
    onIntent: (NewSaleScreenIntent) -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            OrderTotalBar(
                orderTotal = state.orderTotal,
                itemsCount = state.itemsCount,
                unitsCount = state.unitsCount,
                isSaveEnabled = state.isSaveEnabled && !state.isSaving,
                onIntent = onIntent,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.Screen)
                .verticalScroll(rememberScrollState()),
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
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.Item)) {
                    state.items.forEachIndexed { index, item ->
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

@Preview(name = "Portrait", showBackground = true)
@Preview(
    name = "Landscape",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape",
)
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

@Preview(name = "Portrait", showBackground = true)
@Preview(
    name = "Landscape",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape",
)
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

@Preview(name = "Portrait", showBackground = true)
@Preview(
    name = "Landscape",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape",
)
@Composable
private fun NewSaleScreenErrorPreview() {
    val items = listOf(
        SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
        SaleItem(productName = "Calça jeans", quantity = 1, unitValue = 189.9, totalValue = 189.9),
    )
    SalecentralTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        val errorMessage = stringResource(R.string.new_sale_save_error)
        val retryLabel = stringResource(R.string.new_sale_retry_action)
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar(
                message = errorMessage,
                actionLabel = retryLabel,
                withDismissAction = true,
            )
        }
        NewSaleScreenContent(
            state = NewSaleState(
                customerName = "Maria Silva",
                items = items,
                orderTotal = items.sumOf { it.totalValue },
                itemsCount = items.size,
                unitsCount = items.sumOf { it.quantity },
                isSaveEnabled = true,
                isSaving = false,
            ),
            onIntent = {},
            onNavigateBack = {},
            snackbarHostState = snackbarHostState,
        )
    }
}