package com.example.restoran.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.restoran.vm.HistoryViewModel

@Composable
fun HistoryScreen(vm: HistoryViewModel, onOpen: (Long) -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { if (!vm.loaded) vm.refresh() }

    Column(Modifier.fillMaxSize()) {
        Text("Riwayat Pesanan", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(search, { search = it }, label = { Text("Cari ID pesanan") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, modifier = Modifier.weight(1f))
            Button(onClick = { search.toLongOrNull()?.let(onOpen) }) { Text("Buka") }
        }
        TextButton(onClick = vm::refresh, enabled = !vm.loading) { Text("Muat ulang") }
        LoadState(vm.loading, vm.error, vm.orders.isNotEmpty(), vm::refresh)
        if (vm.loaded && vm.orders.isEmpty()) Text("Belum ada pesanan.")
        LazyColumn(Modifier.weight(1f)) {
            items(vm.orders, key = { it.id }) { o ->
                ListItem(
                    headlineContent = { Text("Pesanan #${o.id} - Meja ${o.nomor_meja ?: "-"}") },
                    supportingContent = { Text("${o.status ?: "-"}  ${o.dibuat_pada ?: ""}") },
                    trailingContent = { Text(rupiah(o.total_rupiah)) },
                    modifier = Modifier.clickable { onOpen(o.id) }
                )
                HorizontalDivider()
            }
            if (vm.next != null) item {
                Button(onClick = vm::more, enabled = !vm.loading, modifier = Modifier.fillMaxWidth()) {
                    Text("Muat halaman berikutnya")
                }
            }
        }
    }
}
