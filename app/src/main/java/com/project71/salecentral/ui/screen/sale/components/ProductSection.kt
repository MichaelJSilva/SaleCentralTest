package com.project71.salecentral.ui.screen.sale.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.project71.salecentral.R
import com.project71.salecentral.ui.screen.sale.NewSaleScreenIntent
import com.project71.salecentral.ui.screen.sale.ProductDraft
import com.project71.salecentral.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductSection(
    draft: ProductDraft,
    itemsInOrder: Int,
    isAddItemEnabled: Boolean,
    onIntent: (NewSaleScreenIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val focusManager = LocalFocusManager.current

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.Item),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = stringResource(R.string.new_sale_product_section_icon_description),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(Spacing.Item))
                Text(
                    text = stringResource(R.string.new_sale_product_section_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.new_sale_items_in_order_format, itemsInOrder),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SaleTextField(
                value = draft.name,
                onValueChange = { onIntent(NewSaleScreenIntent.OnProductNameChange(it)) },
                label = stringResource(R.string.new_sale_product_name_label),
                keyboardType = KeyboardType.Text,
                capitalization = KeyboardCapitalization.Words,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.Item),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SaleTextField(
                    value = draft.quantity,
                    onValueChange = { onIntent(NewSaleScreenIntent.OnQuantityChange(it)) },
                    label = stringResource(R.string.new_sale_quantity_label),
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                )
                SaleTextField(
                    value = draft.unitValue,
                    onValueChange = { onIntent(NewSaleScreenIntent.OnUnitValueChange(it)) },
                    label = stringResource(R.string.new_sale_unit_value_label),
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.new_sale_item_total_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatter.format(draft.itemTotal),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                FilledTonalButton(
                    onClick = {
                        focusManager.clearFocus()
                        onIntent(NewSaleScreenIntent.OnAddItemClick)
                    },
                    enabled = isAddItemEnabled,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.new_sale_add_item_icon_description),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(Spacing.Item))
                    Text(stringResource(R.string.new_sale_add_item_button))
                }
            }
        }
    }
}