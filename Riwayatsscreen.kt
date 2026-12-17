package com.example.aplikasirestoran.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasirestoran.viewmodel.RiwayatViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun waktuWib(utc: String): String =
    Instant.parse(utc)
        .atZone(ZoneId.of("Asia/Jakarta"))
        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm 'WIB'"))

@Composable
fun RiwayatScreen(onBuka: (String) -> Unit, vm: RiwayatViewModel = viewModel()) {
    LaunchedEffect(Unit) { vm.muatAwal() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        vm.galat?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Button(onClick = { if (vm.daftar.isEmpty()) vm.muatAwal() else vm.muatBerikutnya() }) {
                Text("Coba lagi")
            }
        }

        if (vm.daftar.isEmpty() && !vm.memuat && vm.galat == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum ada pesanan.") }
        }

        LazyColumn(Modifier.weight(1f)) {
            items(vm.daftar, key = { it.id }) { p ->
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onBuka(p.id) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pesanan #${p.id}", style = MaterialTheme.typography.titleMedium)
                            Text(p.status)
                        }
                        Text("Meja ${p.nomor_meja}", style = MaterialTheme.typography.bodySmall)
                        Text(waktuWib(p.dibuat_pada), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                if (vm.memuat) {
                    Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (vm.adaLagi && vm.daftar.isNotEmpty()) {
                    Button(
                        onClick = { vm.muatBerikutnya() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Muat berikutnya") }
                }
            }
        }
    }
}