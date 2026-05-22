package com.project71.salecentral.ui.screen.sale.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.project71.salecentral.R

@Composable
fun CustomerField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    SaleTextField(
        value = value,
        onValueChange = onValueChange,
        label = stringResource(R.string.new_sale_customer_label),
        keyboardType = KeyboardType.Text,
        capitalization = KeyboardCapitalization.Words,
        supportingText = stringResource(R.string.new_sale_customer_optional),
        modifier = modifier.fillMaxWidth(),
    )
}
