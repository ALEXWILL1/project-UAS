package com.example.restoran.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoran.data.*
import kotlinx.coroutines.launch
import java.util.UUID

class OrderViewModel : ViewModel() {
    var table by mutableStateOf("")
    var cart by mutableStateOf<Map<String, Int>>(emptyMap()); private set
    var sending by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null); private set
    var result by mutableStateOf<String?>(null); private set
    // Kunci + body yang hasilnya belum diketahui
    var pending by mutableStateOf<Pair<String, NewOrder>?>(null); private set
    // Untuk demonstrasi pengulangan POST (harus menghasilkan 200)
    var last by mutableStateOf<Pair<String, NewOrder>?>(null); private set

    fun add(code: String, qtyText: String): Boolean {
        val qty = qtyText.toIntOrNull()
        val total = (cart[code] ?: 0) + (qty ?: 0)
        message = when {
            code.isEmpty() -> "Pilih makanan dahulu."
            qty == null || qty !in 1..999 || total > 999 -> "Jumlah porsi harus 1-999."
            code !in cart && cart.size >= 50 -> "Maksimal 50 jenis makanan."
            else -> null
        }
        if (message != null) return false
        cart = cart + (code to total)
        return true
    }

    fun remove(code: String) { cart = cart - code }

    // Mengatur jumlah porsi satu makanan langsung (dipakai kolom jumlah di kartu menu)
    fun setQty(code: String, text: String) {
        if (text.isBlank()) { cart = cart - code; message = null; return }
        val n = text.toIntOrNull()
        message = when {
            n == null || n !in 1..999 -> "Jumlah porsi harus 1-999."
            code !in cart && cart.size >= 50 -> "Maksimal 50 jenis makanan."
            else -> null
        }
        if (message == null) cart = cart + (code to n!!)
    }

    // Tombol +  : tambah 1 porsi
    fun inc(code: String) = setQty(code, ((cart[code] ?: 0) + 1).toString())

    // Tombol -  : kurangi 1 porsi, kalau sudah 0 makanan keluar dari keranjang
    fun dec(code: String) {
        val n = (cart[code] ?: 0) - 1
        setQty(code, if (n <= 0) "" else n.toString())
    }

    fun submit(onSuccess: () -> Unit) {
        if (sending) return
        pending?.let { send(it, onSuccess); return }
        val meja = table.toIntOrNull()
        message = when {
            meja == null || meja !in 1..999 -> "Nomor meja harus 1-999."
            cart.isEmpty() -> "Tambahkan minimal satu makanan."
            else -> null
        }
        if (message != null) return
        val body = NewOrder(meja!!, cart.map { NewItem(it.key, it.value) })
        send(UUID.randomUUID().toString() to body, onSuccess)
    }

    fun repeatLast(onSuccess: () -> Unit) { if (!sending) last?.let { send(it, onSuccess) } }

    fun discard() { pending = null; message = null }

    private fun send(request: Pair<String, NewOrder>, onSuccess: () -> Unit) {
        sending = true
        message = null
        result = null
        viewModelScope.launch {
            when (val r = apiCall { ApiClient.api.create(request.first, request.second) }) {
                is ApiResult.Ok -> {
                    val o = r.body.data!!
                    result = "HTTP ${r.code}\nID: ${o.id}\nStatus: ${o.status}\nTotal: Rp${o.total_rupiah}"
                    // Jangan kosongkan form bila ini hanya pengulangan
                    if (request != last) { cart = emptyMap(); table = "" }
                    pending = null
                    last = request
                    onSuccess()
                }
                is ApiResult.Fail -> {
                    val unknown = r.code == null || r.code >= 500
                    pending = if (unknown) request else null
                    message = r.message
                }
            }
            sending = false
        }
    }
}