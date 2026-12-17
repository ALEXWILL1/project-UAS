package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.restoran.vm.StatsViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(vm: StatsViewModel) {
    // 0 = tidak ada pemilih, 1 = memilih tanggal awal, 2 = memilih tanggal akhir
    var picking by remember { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Statistik (WIB)", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { picking = 1 }, enabled = !vm.loading, modifier = Modifier.weight(1f)) {
                Text("Dari: ${vm.from}")
            }
            OutlinedButton(onClick = { picking = 2 }, enabled = !vm.loading, modifier = Modifier.weight(1f)) {
                Text("Sampai: ${vm.to}")
            }
        }
        Button(onClick = vm::load, enabled = !vm.loading) { Text("Tampilkan") }
        LoadState(vm.loading, vm.error, vm.stats != null, vm::load)
        vm.stats?.let { s ->
            Text("Hasil: ${vm.from} s/d ${vm.to}", style = MaterialTheme.typography.titleMedium)
            @Composable
            fun Baris(label: String, nilai: String) = ElevatedCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label.replaceFirstChar { it.uppercase() })
                    Text(nilai, style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
            Baris("Jumlah pesanan", "${s.total}")
            s.perStatus.forEach { (status, jumlah) -> Baris(status, "$jumlah") }
            Baris("Nilai pesanan selesai", rupiah(s.nilaiSelesai))
        }
    }

    if (picking != 0) {
        // DatePicker memakai milidetik UTC
        val awal = if (picking == 1) vm.from else vm.to
        val state = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(awal)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { picking = 0 },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val d = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                        if (picking == 1) vm.pickFrom(d) else vm.pickTo(d)
                    }
                    picking = 0
                }) { Text("Pilih") }
            }
        ) { DatePicker(state) }
    }
}