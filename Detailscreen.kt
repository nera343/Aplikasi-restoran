package com.example.aplikasirestoran.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasirestoran.viewmodel.DetailViewModel

@Composable
fun DetailScreen(id: String, onKembali: () -> Unit, vm: DetailViewModel = viewModel()) {
    LaunchedEffect(id) { vm.muat(id) }
    BackHandler { onKembali() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onKembali) { Text("← Kembali") }

        val p = vm.pesanan
        when {
            vm.memuat -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            p == null -> Column {
                Text(vm.galat ?: "Gagal memuat.", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { vm.muat(id) }) { Text("Coba lagi") }
            }

            else -> {
                Text("Pesanan #${p.id}", style = MaterialTheme.typography.headlineSmall)
                Text("Meja ${p.nomor_meja}")
                Text(waktuWib(p.dibuat_pada))
                Text("Status: ${p.status}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))

                LazyColumn(Modifier.weight(1f)) {
                    items(p.items) { it ->
                        Column(Modifier.padding(vertical = 6.dp)) {
                            Text(it.nama_makanan, style = MaterialTheme.typography.titleSmall)
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${it.jumlah_porsi} x ${rupiah(it.harga_satuan_rupiah)}")
                                Text(rupiah(it.subtotal_rupiah))
                            }
                        }
                    }
                }

                Text("Total: ${rupiah(p.total_rupiah)}", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))

                vm.galat?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }

                // Tombol sesuai status saat ini
                when (p.status) {
                    "baru" -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.ubahStatus(p.id, "diproses") },
                            enabled = !vm.mengubah
                        ) { Text("Proses") }
                        OutlinedButton(
                            onClick = { vm.ubahStatus(p.id, "dibatalkan") },
                            enabled = !vm.mengubah
                        ) { Text("Batalkan") }
                    }

                    "diproses" -> Button(
                        onClick = { vm.ubahStatus(p.id, "selesai") },
                        enabled = !vm.mengubah
                    ) { Text("Selesaikan") }

                    else -> Text("Tidak ada tindakan lanjutan.")
                }
            }
        }
    }
}