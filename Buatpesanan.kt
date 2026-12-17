package com.example.aplikasirestoran.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasirestoran.model.ItemRequest
import com.example.aplikasirestoran.model.Makanan
import com.example.aplikasirestoran.model.Pesanan
import com.example.aplikasirestoran.model.PesananRequest
import com.example.aplikasirestoran.network.ApiClient
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

class BuatPesananViewModel : ViewModel() {
    var menu by mutableStateOf<List<Makanan>>(emptyList())
    var memuat by mutableStateOf(true)
    var galatMenu by mutableStateOf<String?>(null)

    var meja by mutableStateOf("")
    val jumlah = mutableStateMapOf<String, Int>()

    var mengirim by mutableStateOf(false)
    var galat by mutableStateOf<String?>(null)
    var hasil by mutableStateOf<Pesanan?>(null)

    // Kunci unik: dipakai ulang kalau isi pesanan sama dan hasil kirim belum jelas
    private var kunci: String? = null
    private var bodyTerakhir: PesananRequest? = null

    fun muatMenu() {
        memuat = true
        galatMenu = null
        viewModelScope.launch {
            try {
                menu = ApiClient.api.getMenu().data
            } catch (e: IOException) {
                galatMenu = "Tidak bisa terhubung. Periksa koneksi internet."
            } catch (e: Exception) {
                galatMenu = "Gagal memuat menu."
            } finally {
                memuat = false
            }
        }
    }

    fun ubahJumlah(kode: String, selisih: Int) {
        val baru = ((jumlah[kode] ?: 0) + selisih).coerceIn(0, 999)
        jumlah[kode] = baru
    }

    fun kirim() {
        if (mengirim) return // cegah klik ganda

        val nomor = meja.toIntOrNull()
        if (nomor == null || nomor !in 1..999) {
            galat = "Nomor meja harus angka 1–999."
            return
        }
        val items = jumlah.filter { it.value > 0 }.map { ItemRequest(it.key, it.value) }
        if (items.isEmpty()) {
            galat = "Pilih minimal 1 makanan."
            return
        }
        if (items.size > 50) {
            galat = "Maksimal 50 jenis makanan."
            return
        }

        val body = PesananRequest(nomor, items)
        if (kunci == null || body != bodyTerakhir) {
            kunci = UUID.randomUUID().toString()
            bodyTerakhir = body
        }

        mengirim = true
        galat = null
        viewModelScope.launch {
            try {
                val r = ApiClient.api.buatPesanan(kunci!!, body)
                if (r.isSuccessful) {
                    hasil = r.body()?.data
                    kunci = null
                    bodyTerakhir = null
                    jumlah.clear()
                    meja = ""
                } else {
                    galat = pesanGagal(r.code(), r.errorBody()?.string())
                }
            } catch (e: IOException) {
                galat = "Koneksi terputus. Tekan Kirim lagi untuk mencoba ulang."
            } finally {
                mengirim = false
            }
        }
    }

    fun tutupHasil() { hasil = null }

    private fun pesanGagal(kode: Int, isi: String?): String = when (kode) {
        400 -> "Format permintaan salah."
        401 -> "Username atau password salah."
        404 -> "Alamat API tidak ditemukan."
        409 -> "Konflik kunci atau status. Coba buat pesanan baru."
        415 -> "Content-Type tidak diterima server."
        422 -> try {
            JSONObject(isi ?: "").optString("pesan").ifBlank { "Data tidak valid." }
        } catch (e: Exception) { "Data tidak valid." }
        else -> "Gangguan server (kode $kode)."
    }
}