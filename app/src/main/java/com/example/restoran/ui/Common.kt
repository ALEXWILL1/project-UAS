package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

fun rupiah(value: Long?): String =
    if (value == null) "-" else "Rp" + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)

@Composable
fun LoadState(loading: Boolean, error: String?, hasOldData: Boolean = false, retry: () -> Unit) {
    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (error != null) Column(Modifier.padding(vertical = 8.dp)) {
        Text(error, color = MaterialTheme.colorScheme.error)
        if (hasOldData) Text("Menampilkan data terakhir yang berhasil dimuat.")
        OutlinedButton(onClick = retry, enabled = !loading) { Text("Coba lagi") }
    }
}
