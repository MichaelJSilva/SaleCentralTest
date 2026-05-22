package com.project71.salecentral.ui.screen.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.project71.salecentral.R
import com.project71.salecentral.domain.model.Sale
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderDetailHeaderCard(
    sale: Sale,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val hasCustomer = !sale.customerName.isNullOrBlank()
    val customerDisplay = sale.customerName?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_sale_no_customer)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(Spacing.CardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasCustomer) {
                        Text(
                            text = customerDisplay.first().uppercaseChar().toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(start = Spacing.Section),
                ) {
                    Text(
                        text = stringResource(R.string.order_detail_customer_label),
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
                    )
                    Text(
                        text = customerDisplay,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.Section))

            Text(
                text = stringResource(R.string.order_detail_order_total_label),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
            )
            Text(
                text = formatter.format(sale.totalValue),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview
@Composable
private fun OrderDetailHeaderCardPreview() {
    SalecentralTheme {
        OrderDetailHeaderCard(
            sale = Sale(
                id = 1L,
                customerName = "Maria Costa",
                items = listOf(
                    SaleItem(productName = "Bolo de cenoura", quantity = 2, unitValue = 35.0, totalValue = 70.0),
                ),
                totalValue = 182.0,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}

@Preview
@Composable
private fun OrderDetailHeaderCardNoCustomerPreview() {
    SalecentralTheme {
        OrderDetailHeaderCard(
            sale = Sale(
                id = 2L,
                customerName = null,
                items = emptyList(),
                totalValue = 42.0,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}
