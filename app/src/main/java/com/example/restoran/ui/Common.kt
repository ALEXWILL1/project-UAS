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

@Composable
fun StatusChip(status: String?) {
    val color = when (status) {
        "baru" -> androidx.compose.ui.graphics.Color(0xFF1565C0)
        "diproses" -> androidx.compose.ui.graphics.Color(0xFFB26A00)
        "selesai" -> androidx.compose.ui.graphics.Color(0xFF2E7D32)
        else -> androidx.compose.ui.graphics.Color(0xFFC62828)
    }
    Surface(color = color, contentColor = androidx.compose.ui.graphics.Color.White,
        shape = MaterialTheme.shapes.small) {
        Text(status?.replaceFirstChar { it.uppercase() } ?: "-",
            Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium)
    }
}
