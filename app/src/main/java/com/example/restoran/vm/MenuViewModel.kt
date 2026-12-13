package com.example.restoran.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoran.data.*
import kotlinx.coroutines.launch

class MenuViewModel : ViewModel() {
    var menu by mutableStateOf<List<Menu>>(emptyList()); private set
    var loading by mutableStateOf(false); private set
    var loaded by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    fun load() {
        if (loading) return
        loading = true
        error = null
        viewModelScope.launch {
            when (val r = apiCall { ApiClient.api.menu() }) {
                is ApiResult.Ok -> { menu = r.body.data.orEmpty(); loaded = true }
                is ApiResult.Fail -> error = r.message
            }
            loading = false
        }
    }
}
