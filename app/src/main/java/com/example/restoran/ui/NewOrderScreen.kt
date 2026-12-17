package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.restoran.vm.MenuViewModel
import com.example.restoran.vm.OrderViewModel

private val number = KeyboardOptions(keyboardType = KeyboardType.Number)

@Composable
fun NewOrderScreen(vm: OrderViewModel, menu: MenuViewModel, onSuccess: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    val editable = !vm.sending && vm.pending == null

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Pesanan Baru", style = MaterialTheme.typography.headlineMedium)
        LoadState(menu.loading, menu.error, menu.menu.isNotEmpty(), menu::load)
        OutlinedTextField(vm.table, { vm.table = it }, label = { Text("Nomor meja") },
            keyboardOptions = number, enabled = editable, modifier = Modifier.fillMaxWidth())
        Text("Pilih makanan", style = MaterialTheme.typography.labelLarge)
        if (menu.loaded && menu.menu.isEmpty()) {
            Text("Belum ada makanan aktif.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                menu.menu.forEach { m ->
                    val selected = code == m.kode_makanan
                    OutlinedCard(
                        onClick = { code = m.kode_makanan },
                        enabled = editable,
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = null, enabled = editable)
                            Spacer(Modifier.width(8.dp))
                            Text(m.nama_makanan, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                rupiah(m.harga_rupiah),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
        OutlinedTextField(qty, { qty = it }, label = { Text("Jumlah porsi") },
            keyboardOptions = number, enabled = editable, modifier = Modifier.fillMaxWidth())
        OutlinedButton(onClick = { if (vm.add(code, qty)) qty = "1" }, enabled = editable) { Text("Tambah item") }

        vm.cart.forEach { (kode, jumlah) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${menu.menu.find { it.kode_makanan == kode }?.nama_makanan ?: kode} x $jumlah")
                TextButton(onClick = { vm.remove(kode) }, enabled = editable) { Text("Hapus") }
            }
        }

        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { vm.submit(onSuccess) }, enabled = !vm.sending, modifier = Modifier.fillMaxWidth()) {
            Text(if (vm.sending) "Mengirim..." else if (vm.pending != null) "Kirim ulang pesanan yang sama" else "Kirim pesanan")
        }
        if (vm.pending != null) {
            Text("Hasil pengiriman belum diketahui. Cek Riwayat sebelum membuat transaksi baru.")
            TextButton(onClick = vm::discard, enabled = !vm.sending) { Text("Buang kunci, ubah pesanan") }
        }
        vm.result?.let { Card(Modifier.fillMaxWidth()) { Text(it, Modifier.padding(16.dp)) } }
        if (vm.last != null) {
            TextButton(onClick = { vm.repeatLast(onSuccess) }, enabled = editable) {
                Text("Uji: ulangi POST terakhir (kunci sama)")
            }
        }
    }
}
