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
    var showPicker by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Statistik Harian (WIB)", style = MaterialTheme.typography.headlineMedium)
        OutlinedButton(onClick = { showPicker = true }, enabled = !vm.loading) { Text("Tanggal: ${vm.date}") }
        Button(onClick = vm::load, enabled = !vm.loading) { Text("Tampilkan") }
        LoadState(vm.loading, vm.error, vm.stats != null, vm::load)
        vm.stats?.let { s ->
            Text("Jumlah pesanan: ${s.total}", style = MaterialTheme.typography.titleLarge)
            s.perStatus.forEach { (status, jumlah) -> Text("$status: $jumlah") }
            Text("Nilai pesanan selesai: ${rupiah(s.nilaiSelesai)}", style = MaterialTheme.typography.titleMedium)
        }
    }

    if (showPicker) {
        // DatePicker memakai milidetik UTC
        val state = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(vm.date)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        vm.pick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    showPicker = false
                }) { Text("Pilih") }
            }
        ) { DatePicker(state) }
    }
}
