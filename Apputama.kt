package com.example.aplikasirestoran.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun AppUtama() {
    var tab by remember { mutableIntStateOf(0) }
    var detailId by remember { mutableStateOf<String?>(null) }
    val judul = listOf("Menu", "Pesanan baru", "Riwayat")

    val id = detailId
    if (id != null) {
        DetailScreen(id = id, onKembali = { detailId = null })
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                judul.forEachIndexed { i, nama ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = {},
                        label = { Text(nama) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> MenuScreen()
                1 -> PesananBaruScreen()
                2 -> RiwayatScreen(onBuka = { detailId = it })
            }
        }
    }
}