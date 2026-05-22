package com.project71.salecentral.ui.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.screen.detail.components.DeleteSaleDialog
import com.project71.salecentral.ui.screen.detail.components.OrderDetailHeaderCard
import com.project71.salecentral.ui.screen.detail.components.OrderDetailItemRow
import com.project71.salecentral.ui.screen.detail.components.OrderDetailTotalsCard
import com.project71.salecentral.ui.screen.detail.components.SectionOrderInfo
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun OrderDetailScreen(
    saleId: Long,
    onNavigateBack: () -> Unit = {},
    viewModel: OrderDetailViewModel = koinViewModel { parametersOf(saleId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OrderDetailEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    LaunchedEffect(state.isLoading, state.sale) {
        if (!state.isLoading && state.sale == null) onNavigateBack()
    }

    OrderDetailScreenContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OrderDetailScreenContent(
    state: OrderDetailState,
    onIntent: (OrderDetailIntent) -> Unit,
) {
    if (state.isConfirmingDelete) {
        DeleteSaleDialog(
            onConfirm = { onIntent(OrderDetailIntent.OnConfirmDelete) },
            onDismiss = { onIntent(OrderDetailIntent.OnDismissDelete) },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.order_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = { onIntent(OrderDetailIntent.OnBackClick) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.order_detail_back_description),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onIntent(OrderDetailIntent.OnDeleteClick) }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.order_detail_delete_description),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val sale = state.sale ?: return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                horizontal = Spacing.Screen,
                vertical = Spacing.Section,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.Section),
        ) {
            item { OrderDetailHeaderCard(sale = sale) }

            item { SectionOrderInfo(sale = sale) }

            item {
                Text(
                    text = stringResource(R.string.order_detail_items_section_label),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    sale.items.forEachIndexed { index, item ->
                        OrderDetailItemRow(item = item, index = index + 1)
                        if (index < sale.items.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = Spacing.Section))
                        }
                    }
                }
            }

            item { OrderDetailTotalsCard(sale = sale) }
        }
    }
}

@Preview
@Composable
private fun OrderDetailScreenPreview() {
    SalecentralTheme {
        OrderDetailScreenContent(
            state = OrderDetailState(
                isLoading = false,
                sale = Sale(
                    id = 1L,
                    customerName = "Maria Costa",
                    items = listOf(
                        SaleItem(productName = "Bolo de cenoura", quantity = 2, unitValue = 35.0, totalValue = 70.0),
                        SaleItem(productName = "Brigadeiro gourmet (12)", quantity = 4, unitValue = 28.0, totalValue = 112.0),
                    ),
                    totalValue = 182.0,
                    createdAt = System.currentTimeMillis(),
                ),
            ),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun OrderDetailScreenLoadingPreview() {
    SalecentralTheme {
        OrderDetailScreenContent(
            state = OrderDetailState(isLoading = true),
            onIntent = {},
        )
    }
}
