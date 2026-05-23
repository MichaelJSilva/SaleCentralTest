package com.project71.salecentral.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onNavigateToNewSale: () -> Unit = {},
    onNavigateToDetail: (saleId: Long) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.homeScreenState.collectAsStateWithLifecycle()
    HomeScreenContent(
        state = state,
        onNavigateToNewSale = onNavigateToNewSale,
        onNavigateToDetail = onNavigateToDetail,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
    state: HomeScreenState,
    onNavigateToNewSale: () -> Unit = {},
    onNavigateToDetail: (saleId: Long) -> Unit = {},
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_title)) },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = Spacing.Screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.Item),
            contentPadding = PaddingValues(bottom = Spacing.Section),
        ) {
            item {
                TotalSalesCard(
                    total = state.totalSales,
                    salesCount = state.sales.size,
                )
            }
            item {
                Button(
                    onClick = onNavigateToNewSale,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Spacing.ButtonCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(Spacing.Item))
                    Text(stringResource(R.string.home_new_sale_button))
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.Section, bottom = Spacing.Section),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_orders_section_title),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.home_orders_section_filter),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.sales) { sale ->
                SingleSaleCard(
                    sale = sale,
                    onClick = { onNavigateToDetail(sale.id) },
                )
            }
        }
    }
}

@Preview(name = "Portrait", showBackground = true)
@Preview(
    name = "Landscape",
    showBackground = true,
    device = "spec:parent=pixel_5,orientation=landscape",
)
@Composable
private fun HomeScreenPreview() {
    val sales = listOf(
        Sale(
            id = 1L,
            customerName = "Maria Costa",
            items = listOf(
                SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
                SaleItem(productName = "Calça", quantity = 4, unitValue = 20.5, totalValue = 82.0),
            ),
            totalValue = 181.8,
            createdAt = System.currentTimeMillis(),
        ),
        Sale(
            id = 2L,
            customerName = null,
            items = listOf(
                SaleItem(productName = "Tênis", quantity = 1, unitValue = 99.2, totalValue = 99.2),
            ),
            totalValue = 99.2,
            createdAt = System.currentTimeMillis() - 24 * 60 * 60 * 1000L,
        ),
    )
    SalecentralTheme {
        HomeScreenContent(
            state = HomeScreenState(
                sales = sales,
                totalSales = sales.sumOf { it.totalValue },
                isLoading = false,
            )
        )
    }
}
