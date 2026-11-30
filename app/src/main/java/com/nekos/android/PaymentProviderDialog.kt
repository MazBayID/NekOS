package com.nekos.android

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PaymentProviderDialog(
    skinName: String,
    priceIdr: Long,
    priceUsd: Double,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedProvider by remember(skinName) { mutableStateOf("doku") }
    val idrPrice = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("id", "ID"))
        .apply { maximumFractionDigits = 0 }.format(priceIdr)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PILIH PEMBAYARAN", fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(skinName, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = false, onClick = null, enabled = false)
                    Text("Midtrans · Nonaktif", color = Color(0xFF8A8A8A), fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedProvider == "doku",
                        onClick = { selectedProvider = "doku" }
                    )
                    Text("DOKU · $idrPrice", fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedProvider == "paypal",
                        onClick = { selectedProvider = "paypal" }
                    )
                    Text("PayPal · US${String.format(java.util.Locale.US, "%.2f", priceUsd)}", fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedProvider) }) { Text("LANJUTKAN") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("BATAL") }
        }
    )
}
