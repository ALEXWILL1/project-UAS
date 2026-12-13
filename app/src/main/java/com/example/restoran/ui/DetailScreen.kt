package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.restoran.data.Order
import com.example.restoran.vm.DetailViewModel

@Composable
fun DetailScreen(vm: DetailViewModel, id: Long, onBack: () -> Unit, onUpdated: (Order) -> Unit) {
    LaunchedEffect(id) { vm.load(id) }
    val order = vm.order?.takeIf { it.id == id }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text("< Kembali") }
        Text("Detail Pesanan #$id", style = MaterialTheme.typography.headlineMedium)
        LoadState(vm.loading, vm.error, order != null) { vm.load(id) }
        if (order == null) return@Column

        Text("Meja: ${order.nomor_meja ?: "-"}")
        Text("Status: ${order.status}")
        order.dibuat_pada?.let { Text("Dibuat: $it") }
        HorizontalDivider()
        order.items.orEmpty().forEach { item ->
            val subtotal = item.subtotal_rupiah ?: item.harga_rupiah?.times(item.jumlah_porsi)
            Text("${item.nama_makanan ?: item.kode_makanan} x ${item.jumlah_porsi}")
            Text("Subtotal: ${rupiah(subtotal)}")
        }
        HorizontalDivider()
        Text("Total: ${rupiah(order.total_rupiah)}", style = MaterialTheme.typography.titleLarge)

        val actions = when (order.status) {
            "baru" -> listOf("Proses" to "diproses", "Batalkan" to "dibatalkan")
            "diproses" -> listOf("Selesaikan" to "selesai")
            else -> emptyList()
        }
        actions.forEach { (label, status) ->
            Button(onClick = { vm.update(status, onUpdated) }, enabled = !vm.loading,
                modifier = Modifier.fillMaxWidth()) { Text(label) }
        }
    }
}
