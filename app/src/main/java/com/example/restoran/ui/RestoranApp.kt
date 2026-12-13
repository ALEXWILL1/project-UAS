package com.example.restoran.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restoran.vm.*

@Composable
fun RestoranApp() = RestoranTheme {
    Surface(Modifier.fillMaxSize()) { AppContent() }
}

@Composable
private fun AppContent() {
    val login: LoginViewModel = viewModel()
    if (!login.loggedIn) { LoginScreen(login); return }

    val menu: MenuViewModel = viewModel()
    val order: OrderViewModel = viewModel()
    val history: HistoryViewModel = viewModel()
    val detail: DetailViewModel = viewModel()
    val stats: StatsViewModel = viewModel()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var detailId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { if (!menu.loaded) menu.load() }

    val tabs = listOf(
        "Menu" to Icons.Default.Home, "Pesan" to Icons.Default.Add,
        "Riwayat" to Icons.Default.List, "Statistik" to Icons.Default.DateRange
    )
    Scaffold(bottomBar = {
        NavigationBar {
            tabs.forEachIndexed { i, (label, icon) ->
                NavigationBarItem(
                    selected = tab == i,
                    onClick = { tab = i; detailId = null },
                    icon = { Icon(icon, label) },
                    label = { Text(label) }
                )
            }
        }
    }) { padding ->
        Box(Modifier.padding(padding).consumeWindowInsets(padding).imePadding().padding(horizontal = 16.dp)) {
            val id = detailId
            if (id != null) {
                BackHandler { detailId = null }
                DetailScreen(detail, id, onBack = { detailId = null }, onUpdated = history::patch)
            } else when (tab) {
                0 -> MenuScreen(menu)
                1 -> NewOrderScreen(order, menu, onSuccess = history::refresh)
                2 -> HistoryScreen(history, onOpen = { detailId = it })
                else -> StatsScreen(stats)
            }
        }
    }
}
