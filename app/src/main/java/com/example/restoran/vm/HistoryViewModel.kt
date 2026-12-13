package com.example.restoran.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoran.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {
    var orders by mutableStateOf<List<Order>>(emptyList()); private set
    var next by mutableStateOf<Long?>(null); private set
    var loading by mutableStateOf(false); private set
    var loaded by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    private var job: Job? = null

    fun refresh() = fetch(null)
    fun more() { if (!loading) next?.let { fetch(it) } }

    private fun fetch(before: Long?) {
        job?.cancel()
        loading = true
        error = null
        job = viewModelScope.launch {
            when (val r = apiCall { ApiClient.api.orders(sebelum = before) }) {
                is ApiResult.Ok -> {
                    val page = r.body.data.orEmpty()
                    orders = if (before == null) page else (orders + page).distinctBy { it.id }
                    next = r.body.sebelum_berikutnya
                    loaded = true
                }
                is ApiResult.Fail -> error = r.message
            }
            loading = false
        }
    }

    fun patch(order: Order) {
        orders = orders.map { if (it.id == order.id) it.copy(status = order.status) else it }
    }
}
