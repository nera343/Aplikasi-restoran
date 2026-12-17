package com.example.aplikasirestoran.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasirestoran.model.PesananRingkas
import com.example.aplikasirestoran.network.ApiClient
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class Statistik(
    val jumlah: Int,
    val baru: Int,
    val diproses: Int,
    val selesai: Int,
    val dibatalkan: Int,
    val nilaiSelesai: Int
)

class StatistikViewModel : ViewModel() {
    var memuat by mutableStateOf(false)
    var hasil by mutableStateOf<Statistik?>(null)
    var galat by mutableStateOf<String?>(null)

    fun tampilkan(tanggal: LocalDate) {
        if (memuat) return
        memuat = true
        galat = null
        hasil = null
        viewModelScope.launch {
            try {
                hasil = hitung(tanggal)
            } catch (e: HttpException) {
                galat = when (e.code()) {
                    401 -> "Username atau password salah."
                    404 -> "Alamat API tidak ditemukan."
                    else -> "Gangguan server (kode ${e.code()})."
                }
            } catch (e: IOException) {
                galat = "Tidak bisa terhubung. Hasil belum lengkap, coba lagi."
            } finally {
                memuat = false
            }
        }
    }

    private suspend fun hitung(tanggal: LocalDate): Statistik {
        val api = ApiClient.api
        val zona = ZoneId.of("Asia/Jakarta")

        // 1. Ambil semua halaman sampai null (ID dihitung sekali)
        val semua = mutableMapOf<String, PesananRingkas>()
        var kursor: String? = null
        do {
            val h = api.getPesanan(kursor)
            h.data.forEach { semua[it.id] = it }
            kursor = h.sebelum_berikutnya
        } while (kursor != null)

        // 2. Ubah ke WIB lalu saring sesuai tanggal pilihan
        val terpilih = semua.values.filter {
            Instant.parse(it.dibuat_pada).atZone(zona).toLocalDate() == tanggal
        }

        // 3. Hitung per status
        fun hitung(s: String) = terpilih.count { it.status == s }

        // 4. Jumlahkan total pesanan selesai (ambil detail)
        var nilai = 0
        terpilih.filter { it.status == "selesai" }.forEach {
            nilai += api.getDetail(it.id).data.total_rupiah
        }

        return Statistik(
            jumlah = terpilih.size,
            baru = hitung("baru"),
            diproses = hitung("diproses"),
            selesai = hitung("selesai"),
            dibatalkan = hitung("dibatalkan"),
            nilaiSelesai = nilai
        )
    }
}