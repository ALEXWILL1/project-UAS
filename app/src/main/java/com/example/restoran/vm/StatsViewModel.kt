package com.example.restoran.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoran.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

data class Stats(
    val total: Int,
    val perStatus: Map<String, Int>,
    val nilaiSelesai: Long,
    val rataRataSelesai: Long
)

class StatsViewModel : ViewModel() {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val today = LocalDate.now(zone).toString()
    var from by mutableStateOf(today); private set
    var to by mutableStateOf(today); private set
    var stats by mutableStateOf<Stats?>(null); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    // Format yyyy-MM-dd bisa dibandingkan sebagai teks
    fun pickFrom(date: String) {
        from = date
        if (to < date) to = date
        stats = null; error = null
    }

    fun pickTo(date: String) {
        to = date
        if (from > date) from = date
        stats = null; error = null
    }

    fun pickPresetDays(daysBack: Long) {
        val now = LocalDate.now(zone)
        from = now.minusDays(daysBack).toString()
        to = now.toString()
        stats = null; error = null
    }

    fun load() {
        if (loading) return
        loading = true
        error = null
        val f = from
        val t = to
        viewModelScope.launch {
            val all = mutableMapOf<Long, Order>() // setiap ID dihitung sekali
            var before: Long? = null
            var failure: String? = null
            do {
                when (val r = apiCall { ApiClient.api.orders(before, f, t) }) {
                    is ApiResult.Ok -> {
                        r.body.data.orEmpty().forEach { all[it.id] = it }
                        val next = r.body.sebelum_berikutnya
                        if (next != null && next == before) failure = "Halaman API berulang."
                        before = next
                    }
                    is ApiResult.Fail -> failure = r.message
                }
            } while (before != null && failure == null)

            // Lengkapi dari detail jika daftar tidak memuat status atau total
            for (o in all.values.toList()) {
                if (failure != null) break
                if (o.status == null || (o.status == "selesai" && o.total_rupiah == null)) {
                    when (val r = apiCall { ApiClient.api.detail(o.id) }) {
                        is ApiResult.Ok -> all[o.id] = r.body.data!!
                        is ApiResult.Fail -> failure = r.message
                    }
                }
            }

            // Buang hasil jika rentang tanggal diganti saat memuat
            if (f == from && t == to) {
                if (failure == null) {
                    val list = all.values
                    val perStatus = listOf("baru", "diproses", "selesai", "dibatalkan")
                        .associateWith { s -> list.count { it.status == s } }
                    val nilaiSelesai = list.filter { it.status == "selesai" }
                        .sumOf { it.total_rupiah ?: 0L }
                    val jumlahSelesai = perStatus["selesai"] ?: 0
                    val rataRata = if (jumlahSelesai > 0) nilaiSelesai / jumlahSelesai else 0L
                    stats = Stats(list.size, perStatus, nilaiSelesai, rataRata)
                } else error = failure
            }
            loading = false
        }
    }
}