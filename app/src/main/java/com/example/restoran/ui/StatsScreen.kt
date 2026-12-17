package com.example.restoran.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.restoran.vm.StatsViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(vm: StatsViewModel) {
    // 0 = tidak ada pemilih, 1 = memilih tanggal awal, 2 = memilih tanggal akhir
    var picking by remember { mutableIntStateOf(0) }
    val today = remember { LocalDate.now(ZoneId.of("Asia/Jakarta")) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Statistik (WIB)", style = MaterialTheme.typography.headlineMedium)

        // Pintasan rentang cepat
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val presets = listOf("Hari ini" to 0L, "7 hari" to 6L, "30 hari" to 29L)
            presets.forEach { (label, daysBack) ->
                val active = vm.from == today.minusDays(daysBack).toString() && vm.to == today.toString()
                FilterChip(
                    selected = active,
                    onClick = { vm.pickPresetDays(daysBack) },
                    enabled = !vm.loading,
                    label = { Text(label) }
                )
            }
        }

        // Pemilih rentang tanggal Dari - Sampai
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { picking = 1 },
                enabled = !vm.loading,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Dari", style = MaterialTheme.typography.labelSmall)
                    Text(vm.from, style = MaterialTheme.typography.labelLarge)
                }
            }
            OutlinedButton(
                onClick = { picking = 2 },
                enabled = !vm.loading,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sampai", style = MaterialTheme.typography.labelSmall)
                    Text(vm.to, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Button(onClick = vm::load, enabled = !vm.loading, modifier = Modifier.fillMaxWidth()) {
            Text(if (vm.loading) "Memuat..." else "Tampilkan")
        }

        LoadState(vm.loading, vm.error, vm.stats != null, vm::load)

        vm.stats?.let { s ->
            val periode = if (vm.from == vm.to) vm.from else "${vm.from} s/d ${vm.to}"

            // Kartu 1: Ringkasan Utama (Omzet, Total Pesanan, Rata-rata)
            ElevatedCard(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Periode: $periode", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Column {
                        Text("Nilai Pesanan Selesai", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(rupiah(s.nilaiSelesai), style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Total Pesanan", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("${s.total} pesanan", style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text("Rata-rata Selesai", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(rupiah(s.rataRataSelesai), style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }

            // Kartu 2: Rincian Status dalam Grid 2x2 yang ringkas
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Rincian per Status", style = MaterialTheme.typography.titleMedium)
                    if (s.total == 0) {
                        Text("Belum ada pesanan pada rentang tanggal ini.",
                            style = MaterialTheme.typography.bodyMedium)
                    } else {
                        val entries = s.perStatus.entries.toList()
                        entries.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { (status, jumlah) ->
                                    val persen = (jumlah * 100) / s.total
                                    Surface(
                                        Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Column(
                                            Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            StatusChip(status)
                                            Row(
                                                Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                Text("$jumlah", style = MaterialTheme.typography.titleLarge)
                                                Text("$persen%", style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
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
