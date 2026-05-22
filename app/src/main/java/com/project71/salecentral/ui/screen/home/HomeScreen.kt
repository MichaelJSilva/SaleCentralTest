package com.project71.salecentral.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.screen.home.components.SingleSaleCard
import com.project71.salecentral.ui.screen.home.components.TotalSalesCard
import com.project71.salecentral.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToNewSale: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.homeScreenState.collectAsStateWithLifecycle()
    HomeScreenContent(state = state, onNavigateToNewSale = onNavigateToNewSale)
}

@Composable
private fun HomeScreenContent(state: HomeScreenState, onNavigateToNewSale: () -> Unit = {}) {
    Scaffold(modifier = Modifier) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(Spacing.Screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.Item),
        ) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            TotalSalesCard(total = state.totalSales)
            Button(
                onClick = onNavigateToNewSale,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Spacing.ButtonCorner),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(Spacing.Item))
                Text(stringResource(R.string.home_new_sale_button))
            }
            Spacer(modifier = Modifier.height(Spacing.Section))
            Text(
                text = stringResource(R.string.home_orders_section_title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            LazyColumn(modifier = Modifier.padding(vertical = Spacing.Section)) {
                items(state.sales) { sale ->
                    SingleSaleCard(sale = sale)
                    Spacer(modifier = Modifier.height(Spacing.Item))
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    val sales = listOf(
        Sale(
            id = 1L,
            customerName = "Maria Silva",
            items = listOf(
                SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
            ),
            totalValue = 99.8,
            createdAt = 0L,
        ),
        Sale(
            id = 2L,
            customerName = null,
            items = listOf(
                SaleItem(productName = "Calça", quantity = 1, unitValue = 129.9, totalValue = 129.9),
            ),
            totalValue = 129.9,
            createdAt = 0L,
        ),
    )
    HomeScreenContent(
        state = HomeScreenState(
            sales = sales,
            totalSales = sales.sumOf { it.totalValue },
            isLoading = false,
        )
    )
}