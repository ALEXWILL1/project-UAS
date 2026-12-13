package com.example.restoran.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoran.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DetailViewModel : ViewModel() {
    var order by mutableStateOf<Order?>(null); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    private var job: Job? = null

    fun load(id: Long) {
        job?.cancel()
        if (order?.id != id) order = null
        loading = true
        error = null
        job = viewModelScope.launch {
            when (val r = apiCall { ApiClient.api.detail(id) }) {
                is ApiResult.Ok -> order = r.body.data
                is ApiResult.Fail -> error = r.message
            }
            loading = false
        }
    }

    fun update(status: String, onUpdated: (Order) -> Unit) {
        val id = order?.id ?: return
        if (loading) return
        loading = true
        error = null
        job = viewModelScope.launch {
            when (val r = apiCall { ApiClient.api.updateStatus(id, StatusBody(status)) }) {
                is ApiResult.Ok -> r.body.data!!.let { order = it; onUpdated(it) }
                is ApiResult.Fail -> error = r.message
            }
            loading = false
        }
    }
}
