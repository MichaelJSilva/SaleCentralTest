package com.project71.salecentral.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Card
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.homeScreenState.collectAsStateWithLifecycle()
    HomeScreenContent(state = state)
}

@Composable
private fun HomeScreenContent(state: HomeScreenState) {
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    }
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
            TotalSalesCard(total = state.totalSales, formatter = currencyFormatter)
            Button(
                onClick = { },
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
                    SingleSaleCard(sale = sale, formatter = currencyFormatter)
                    Spacer(modifier = Modifier.height(Spacing.Item))
                }
            }
        }
    }
}

@Composable
private fun TotalSalesCard(total: Double, formatter: NumberFormat) {
    Card {
        Column(modifier = Modifier.padding(Spacing.CardPadding)) {
            Text(
                text = stringResource(R.string.home_total_sales_label),
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = formatter.format(total),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Composable
private fun SingleSaleCard(sale: Sale, formatter: NumberFormat) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = sale.productName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = stringResource(R.string.home_sale_units_format, sale.quantity))
            }
            Text(
                text = formatter.format(sale.totalValue),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        HorizontalDivider(
            Modifier.padding(vertical = Spacing.Item),
            DividerDefaults.Thickness,
            DividerDefaults.color,
        )
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    HomeScreenContent(
        state = HomeScreenState(
            sales = listOf(
                Sale(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
                Sale(productName = "Calça", quantity = 1, unitValue = 129.9, totalValue = 129.9),
            ),
            totalSales = 229.7,
            isLoading = false,
        )
    )
}
