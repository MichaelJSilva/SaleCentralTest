package com.project71.salecentral.ui.screen.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.project71.salecentral.R
import com.project71.salecentral.ui.theme.SalecentralTheme
import com.project71.salecentral.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TotalSalesCard(
    total: Double,
    modifier: Modifier = Modifier,
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }

    Card(modifier = modifier.fillMaxWidth()) {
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

@Preview(showBackground = true)
@Composable
private fun TotalSalesCardPreview() {
    SalecentralTheme {
        TotalSalesCard(total = 1284.50)
    }
}

@Preview(showBackground = true)
@Composable
private fun TotalSalesCardZeroPreview() {
    SalecentralTheme {
        TotalSalesCard(total = 0.0)
    }
}