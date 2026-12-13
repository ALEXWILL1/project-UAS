package com.example.restoran.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restoran.data.*
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    var loggedIn by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    fun login(user: String, pass: String) {
        if (loading) return
        loading = true
        error = null
        ApiClient.username = user
        ApiClient.password = pass
        viewModelScope.launch {
            when (val r = apiCall { ApiClient.api.menu() }) {
                is ApiResult.Ok -> loggedIn = true
                is ApiResult.Fail -> error = r.message
            }
            loading = false
        }
    }
}
