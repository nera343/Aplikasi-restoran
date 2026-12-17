package com.example.aplikasirestoran.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasirestoran.viewmodel.BuatPesananViewModel

@Composable
fun PesananBaruScreen(vm: BuatPesananViewModel = viewModel()) {
    LaunchedEffect(Unit) { vm.muatMenu() }

    vm.hasil?.let { p ->
        AlertDialog(
            onDismissRequest = { vm.tutupHasil() },
            confirmButton = { TextButton(onClick = { vm.tutupHasil() }) { Text("OK") } },
            title = { Text("Pesanan berhasil") },
            text = {
                Column {
                    Text("ID: ${p.id}")
                    Text("Status: ${p.status}")
                    Text("Total: ${rupiah(p.total_rupiah)}")
                }
            }
        )
    }

    if (vm.memuat) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (vm.galatMenu != null) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(vm.galatMenu!!)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.muatMenu() }) { Text("Coba lagi") }
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = vm.meja,
            onValueChange = { v -> vm.meja = v.filter { it.isDigit() }.take(3) },
            label = { Text("Nomor meja (1–999)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(Modifier.weight(1f)) {
            items(vm.menu) { m ->
                val n = vm.jumlah[m.kode_makanan] ?: 0
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(m.nama_makanan, style = MaterialTheme.typography.titleMedium)
                        Text(rupiah(m.harga_rupiah), style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = { vm.ubahJumlah(m.kode_makanan, -1) }) { Text("-") }
                    Text("$n", Modifier.padding(horizontal = 12.dp))
                    OutlinedButton(onClick = { vm.ubahJumlah(m.kode_makanan, 1) }) { Text("+") }
                }
            }
        }

        vm.galat?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = { vm.kirim() },
            enabled = !vm.mengirim,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (vm.mengirim) "Mengirim..." else "Kirim pesanan")
        }
    }
}