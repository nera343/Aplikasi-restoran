package com.example.aplikasirestoran.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasirestoran.viewmodel.StatistikViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatistikScreen(vm: StatistikViewModel = viewModel()) {
    var tanggal by remember {
        mutableStateOf(LocalDate.now(ZoneId.of("Asia/Jakarta")))
    }
    var tampilPemilih by remember { mutableStateOf(false) }

    if (tampilPemilih) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis =
                tanggal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { tampilPemilih = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        tanggal = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    tampilPemilih = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilPemilih = false }) { Text("Batal") }
            }
        ) { DatePicker(state = state) }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Statistik harian", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        OutlinedButton(onClick = { tampilPemilih = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Tanggal: " + tanggal.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { vm.tampilkan(tanggal) },
            enabled = !vm.memuat,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (vm.memuat) "Menghitung..." else "Tampilkan") }

        Spacer(Modifier.height(16.dp))

        if (vm.memuat) CircularProgressIndicator()

        vm.galat?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { vm.tampilkan(tanggal) }) { Text("Coba lagi") }
        }

        vm.hasil?.let { h ->
            Text("Jumlah pesanan: ${h.jumlah}", style = MaterialTheme.typography.titleMedium)
            Text("Baru: ${h.baru}")
            Text("Diproses: ${h.diproses}")
            Text("Selesai: ${h.selesai}")
            Text("Dibatalkan: ${h.dibatalkan}")
            Spacer(Modifier.height(8.dp))
            Text(
                "Nilai pesanan selesai: ${rupiah(h.nilaiSelesai)}",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}