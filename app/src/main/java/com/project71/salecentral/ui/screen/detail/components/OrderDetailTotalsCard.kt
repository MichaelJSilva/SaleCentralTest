package com.project71.salecentral.ui.screen.detail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderDetailTotalsCard(
    sale: Sale,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val totalUnits = sale.items.sumOf { it.quantity }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(Spacing.CardPadding)) {
            TotalsRow(
                label = stringResource(R.string.order_detail_items_count_label, sale.items.size),
                value = sale.items.size.toString(),
            )
            TotalsRow(
                label = stringResource(R.string.order_detail_units_label),
                value = totalUnits.toString(),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.Item))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.order_detail_total_label),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatter.format(sale.totalValue),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun TotalsRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview
@Composable
private fun OrderDetailTotalsCardPreview() {
    SalecentralTheme {
        OrderDetailTotalsCard(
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
        )
    }
}
