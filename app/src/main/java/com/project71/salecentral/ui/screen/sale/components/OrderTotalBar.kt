package com.project71.salecentral.ui.screen.sale.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.project71.salecentral.R
import com.project71.salecentral.ui.screen.sale.NewSaleScreenIntent
import com.project71.salecentral.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderTotalBar(
    orderTotal: Double,
    itemsCount: Int,
    unitsCount: Int,
    isSaveEnabled: Boolean,
    onIntent: (NewSaleScreenIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val hasItems = itemsCount > 0

    val containerColor by animateColorAsState(
        targetValue = if (hasItems) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceContainer,
        label = "OrderTotalBar.container",
    )
    val animatedCardColor by animateColorAsState(
        targetValue = if (hasItems) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "OrderTotalBar.mutedLabel",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.Screen, vertical = Spacing.Item),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.new_sale_order_total_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = animatedCardColor,
                    )
                    Text(
                        text = formatter.format(orderTotal),
                        style = MaterialTheme.typography.headlineSmall,
                        color = animatedCardColor,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.new_sale_items_count_format, itemsCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = animatedCardColor,
                    )
                    Text(
                        text = stringResource(R.string.new_sale_units_count_format, unitsCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = animatedCardColor,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.Screen, vertical = Spacing.Item),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Item),
            ) {
                OutlinedButton(
                    onClick = { onIntent(NewSaleScreenIntent.OnCancelClick) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.new_sale_cancel_button))
                }
                Button(
                    onClick = { onIntent(NewSaleScreenIntent.OnSaveClick) },
                    enabled = isSaveEnabled,
                    modifier = Modifier.weight(1.6f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = stringResource(R.string.new_sale_save_icon_description),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(Spacing.Item))
                    Text(stringResource(R.string.new_sale_save_button))
                }
            }
        }
    }
}