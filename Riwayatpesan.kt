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

class RiwayatViewModel : ViewModel() {
    var daftar by mutableStateOf<List<PesananRingkas>>(emptyList())
    var memuat by mutableStateOf(false)
    var galat by mutableStateOf<String?>(null)
    var adaLagi by mutableStateOf(true)
    private var kursor: String? = null

    fun muatAwal() {
        if (memuat) return
        kursor = null
        adaLagi = true
        muat(ulang = true)
    }

    fun muatBerikutnya() {
        if (memuat || !adaLagi) return
        muat(ulang = false)
    }

    private fun muat(ulang: Boolean) {
        memuat = true
        galat = null
        viewModelScope.launch {
            try {
                val r = ApiClient.api.getPesanan(kursor)
                val lama = if (ulang) emptyList() else daftar
                val idAda = lama.map { it.id }.toSet()
                daftar = lama + r.data.filter { it.id !in idAda } // tanpa ID ganda
                kursor = r.sebelum_berikutnya
                adaLagi = kursor != null
            } catch (e: HttpException) {
                galat = when (e.code()) {
                    401 -> "Username atau password salah."
                    404 -> "Alamat API tidak ditemukan."
                    else -> "Gangguan server (kode ${e.code()})."
                }
            } catch (e: IOException) {
                galat = "Tidak bisa terhubung. Periksa koneksi internet."
            } finally {
                memuat = false
            }
        }
    }
}