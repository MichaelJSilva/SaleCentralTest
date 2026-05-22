package com.project71.salecentral.ui.screen.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DividerDefaults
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
fun SingleSaleCard(
    sale: Sale,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val title = sale.customerName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_sale_default_title, sale.id)
    val totalUnits = sale.items.sumOf { it.quantity }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = stringResource(R.string.home_sale_units_format, totalUnits))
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

@Preview(showBackground = true)
@Composable
private fun SingleSaleCardWithCustomerPreview() {
    SalecentralTheme {
        SingleSaleCard(
            sale = Sale(
                id = 1L,
                customerName = "Maria Silva",
                items = listOf(
                    SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
                    SaleItem(productName = "Calça", quantity = 1, unitValue = 129.9, totalValue = 129.9),
                ),
                totalValue = 229.7,
                createdAt = 0L,
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SingleSaleCardWithoutCustomerPreview() {
    SalecentralTheme {
        SingleSaleCard(
            sale = Sale(
                id = 42L,
                customerName = null,
                items = listOf(
                    SaleItem(productName = "Tênis", quantity = 1, unitValue = 299.0, totalValue = 299.0),
                ),
                totalValue = 299.0,
                createdAt = 0L,
            ),
        )
    }
}