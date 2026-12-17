package com.example.aplikasirestoran.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasirestoran.viewmodel.MenuState
import com.example.aplikasirestoran.viewmodel.MenuViewModel
import java.text.NumberFormat
import java.util.Locale

fun rupiah(angka: Int): String =
    "Rp" + NumberFormat.getNumberInstance(Locale("id", "ID")).format(angka)

@Composable
fun MenuScreen(vm: MenuViewModel = viewModel()) {
    LaunchedEffect(Unit) { vm.muat() }

    when (val s = vm.state) {
        is MenuState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }

        is MenuState.Gagal -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(s.pesan)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.muat() }) { Text("Coba lagi") }
        }

        is MenuState.Sukses -> if (s.daftar.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Menu masih kosong.") }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
                items(s.daftar) { m ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(m.nama_makanan, style = MaterialTheme.typography.titleMedium)
                                Text(m.kode_makanan, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(rupiah(m.harga_rupiah))
                        }
                    }
                }
            }
        }
    }
}