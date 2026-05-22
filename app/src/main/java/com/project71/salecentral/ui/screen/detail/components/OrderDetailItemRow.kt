package com.project71.salecentral.ui.screen.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import com.project71.salecentral.domain.model.SaleItem
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderDetailItemRow(
    item: SaleItem,
    index: Int,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Section, vertical = Spacing.Item),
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
                fontWeight = FontWeight.Bold,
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
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OrderDetailItemRowPreview() {
    SalecentralTheme {
        OrderDetailItemRow(
            item = SaleItem(productName = "Bolo de cenoura", quantity = 2, unitValue = 35.0, totalValue = 70.0),
            index = 1,
        )
    }
}
