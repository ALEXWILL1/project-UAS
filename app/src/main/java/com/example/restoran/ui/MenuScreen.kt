package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.restoran.vm.MenuViewModel

@Composable
fun MenuScreen(vm: MenuViewModel) {
    Column(Modifier.fillMaxSize()) {
        Text("Menu", style = MaterialTheme.typography.headlineMedium)
        TextButton(onClick = vm::load, enabled = !vm.loading) { Text("Muat ulang") }
        LoadState(vm.loading, vm.error, vm.menu.isNotEmpty(), vm::load)
        if (vm.loaded && vm.menu.isEmpty()) Text("Belum ada makanan aktif.")
        LazyColumn {
            items(vm.menu) { m ->
                ListItem(
                    headlineContent = { Text(m.nama_makanan) },
                    supportingContent = { Text(m.kode_makanan) },
                    trailingContent = { Text(rupiah(m.harga_rupiah)) }
                )
                HorizontalDivider()
            }
        }
    }
}

