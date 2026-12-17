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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.restoran.vm.MenuViewModel
import com.example.restoran.vm.OrderViewModel

private val number = KeyboardOptions(keyboardType = KeyboardType.Number)

@Composable
fun NewOrderScreen(vm: OrderViewModel, menu: MenuViewModel, onSuccess: () -> Unit) {
    val editable = !vm.sending && vm.pending == null
    val estimasi = vm.cart.entries.sumOf { (k, v) ->
        (menu.menu.find { it.kode_makanan == k }?.harga_rupiah ?: 0L) * v
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Pesanan Baru", style = MaterialTheme.typography.headlineMedium)
        LoadState(menu.loading, menu.error, menu.menu.isNotEmpty(), menu::load)

        OutlinedTextField(
            vm.table, { vm.table = it }, label = { Text("Nomor meja") },
            keyboardOptions = number, singleLine = true, enabled = editable,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Pilih makanan", style = MaterialTheme.typography.titleMedium)
        menu.menu.forEach { m ->
            val jumlah = vm.cart[m.kode_makanan]
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(m.nama_makanan, style = MaterialTheme.typography.titleMedium)
                        Text(rupiah(m.harga_rupiah), color = MaterialTheme.colorScheme.primary)
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { vm.dec(m.kode_makanan) },
                            enabled = editable && jumlah != null,
                            modifier = Modifier.size(36.dp)
                        ) { Text("-") }
                        OutlinedTextField(
                            value = jumlah?.toString() ?: "",
                            onValueChange = { vm.setQty(m.kode_makanan, it) },
                            placeholder = { Text("0", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            keyboardOptions = number, singleLine = true, enabled = editable,
                            modifier = Modifier.width(72.dp)
                        )
                        FilledTonalIconButton(
                            onClick = { vm.inc(m.kode_makanan) },
                            enabled = editable,
                            modifier = Modifier.size(36.dp)
                        ) { Text("+") }
                    }
                }
            }
        }

        if (vm.cart.isNotEmpty()) {
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Estimasi total (${vm.cart.size} jenis)", style = MaterialTheme.typography.titleSmall)
                    Text(rupiah(estimasi), style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { vm.submit(onSuccess) }, enabled = !vm.sending, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (vm.sending) "Mengirim..."
                else if (vm.pending != null) "Kirim ulang pesanan yang sama"
                else "Kirim pesanan"
            )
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