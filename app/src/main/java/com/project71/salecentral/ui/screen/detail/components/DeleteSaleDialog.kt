package com.project71.salecentral.ui.screen.detail.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.project71.salecentral.R
import com.project71.salecentral.ui.theme.SalecentralTheme

@Composable
fun DeleteSaleDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.order_detail_delete_dialog_title)) },
        text = { Text(stringResource(R.string.order_detail_delete_dialog_message)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(stringResource(R.string.order_detail_delete_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.order_detail_delete_dialog_dismiss))
            }
        },
    )
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun DeleteSaleDialogPreview() {
    SalecentralTheme {
        DeleteSaleDialog(onConfirm = {}, onDismiss = {})
    }
}