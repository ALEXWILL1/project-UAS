package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.restoran.vm.MenuViewModel
import androidx.compose.ui.unit.dp

@Composable
fun MenuScreen(vm: MenuViewModel) {
    Column(Modifier.fillMaxSize()) {
        Text("Menu", style = MaterialTheme.typography.headlineMedium)
        TextButton(onClick = vm::load, enabled = !vm.loading) { Text("Muat ulang") }
        LoadState(vm.loading, vm.error, vm.menu.isNotEmpty(), vm::load)
        if (vm.loaded && vm.menu.isEmpty()) Text("Belum ada makanan aktif.")
        LazyColumn {
            items(vm.menu) { m ->
                ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.nama_makanan, style = MaterialTheme.typography.titleMedium)
                            Text(m.kode_makanan, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(rupiah(m.harga_rupiah), color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

