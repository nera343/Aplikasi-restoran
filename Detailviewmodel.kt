package com.example.aplikasirestoran.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasirestoran.model.Pesanan
import com.example.aplikasirestoran.model.StatusRequest
import com.example.aplikasirestoran.network.ApiClient
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class DetailViewModel : ViewModel() {
    var pesanan by mutableStateOf<Pesanan?>(null)
    var memuat by mutableStateOf(true)
    var mengubah by mutableStateOf(false)
    var galat by mutableStateOf<String?>(null)

    fun muat(id: String) {
        pesanan = null
        memuat = true
        galat = null
        viewModelScope.launch {
            try {
                pesanan = ApiClient.api.getDetail(id).data
            } catch (e: Exception) {
                galat = pesanGagal(e)
            } finally {
                memuat = false
            }
        }
    }

    fun ubahStatus(id: String, statusBaru: String) {
        if (mengubah) return // cegah klik ganda
        mengubah = true
        galat = null
        viewModelScope.launch {
            try {
                // tampilan diperbarui dari respons server
                pesanan = ApiClient.api.updateStatus(id, StatusRequest(statusBaru)).data
            } catch (e: Exception) {
                galat = pesanGagal(e)
            } finally {
                mengubah = false
            }
        }
    }

    private fun pesanGagal(e: Exception): String = when (e) {
        is HttpException -> when (e.code()) {
            400 -> "Format permintaan salah."
            401 -> "Username atau password salah."
            404 -> "Pesanan atau alamat API tidak ditemukan."
            409 -> "Perubahan status tidak diizinkan."
            415 -> "Content-Type tidak diterima server."
            422 -> try {
                JSONObject(e.response()?.errorBody()?.string() ?: "")
                    .optString("pesan").ifBlank { "Data tidak valid." }
            } catch (x: Exception) { "Data tidak valid." }
            else -> "Gangguan server (kode ${e.code()})."
        }
        is IOException -> "Tidak bisa terhubung. Periksa koneksi internet."
        else -> "Terjadi kesalahan."
    }
}