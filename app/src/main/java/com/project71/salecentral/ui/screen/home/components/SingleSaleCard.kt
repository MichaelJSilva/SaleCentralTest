package com.project71.salecentral.ui.screen.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun SingleSaleCard(
    sale: Sale,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val noCustomer = stringResource(R.string.home_sale_no_customer)
    val hasCustomer = !sale.customerName.isNullOrBlank()
    val title = if (hasCustomer) sale.customerName!! else noCustomer

    val totalUnits = sale.items.sumOf { it.quantity }
    val itemsLabel = pluralStringResource(R.plurals.home_sale_items_count, sale.items.size, sale.items.size)
    val unitsLabel = stringResource(R.string.home_sale_units_format, totalUnits)

    val todayLabel = stringResource(R.string.home_sale_date_today)
    val yesterdayLabel = stringResource(R.string.home_sale_date_yesterday)
    val dateLabel = remember(sale.createdAt) {
        if (sale.createdAt == 0L) return@remember ""
        val timeFormat = SimpleDateFormat("HH:mm", Locale("pt", "BR"))
        val dateFormat = SimpleDateFormat("dd/MM, HH:mm", Locale("pt", "BR"))
        val cal = Calendar.getInstance().apply { timeInMillis = sale.createdAt }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        when {
            cal.isSameDay(today) -> "$todayLabel, ${timeFormat.format(Date(sale.createdAt))}"
            cal.isSameDay(yesterday) -> "$yesterdayLabel, ${timeFormat.format(Date(sale.createdAt))}"
            else -> dateFormat.format(Date(sale.createdAt))
        }
    }

    val subtitle = buildString {
        append(itemsLabel)
        append(" · ")
        append(unitsLabel)
        if (dateLabel.isNotEmpty()) {
            append(" · ")
            append(dateLabel)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (hasCustomer) {
                Text(
                    text = title.first().uppercaseChar().toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = currencyFormatter.format(sale.totalValue),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun Calendar.isSameDay(other: Calendar): Boolean =
    get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
        get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)

@Preview(showBackground = true)
@Composable
private fun SingleSaleCardWithCustomerPreview() {
    SalecentralTheme {
        SingleSaleCard(
            sale = Sale(
                id = 1L,
                customerName = "Maria Costa",
                items = listOf(
                    SaleItem(productName = "Camiseta", quantity = 2, unitValue = 49.9, totalValue = 99.8),
                    SaleItem(productName = "Calça", quantity = 4, unitValue = 20.5, totalValue = 82.0),
                ),
                totalValue = 182.0,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SingleSaleCardNoCustomerPreview() {
    SalecentralTheme {
        SingleSaleCard(
            sale = Sale(
                id = 42L,
                customerName = null,
                items = listOf(
                    SaleItem(productName = "Tênis", quantity = 1, unitValue = 42.0, totalValue = 42.0),
                ),
                totalValue = 42.0,
                createdAt = System.currentTimeMillis() - 24 * 60 * 60 * 1000L,
            ),
        )
    }
}
