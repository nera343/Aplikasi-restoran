package com.example.aplikasirestoran.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasirestoran.model.Makanan
import com.example.aplikasirestoran.network.ApiClient
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface MenuState {
    data object Loading : MenuState
    data class Sukses(val daftar: List<Makanan>) : MenuState
    data class Gagal(val pesan: String) : MenuState
}

class MenuViewModel : ViewModel() {
    var state by mutableStateOf<MenuState>(MenuState.Loading)
        private set

    fun muat() {
        state = MenuState.Loading
        viewModelScope.launch {
            state = try {
                MenuState.Sukses(ApiClient.api.getMenu().data)
            } catch (e: HttpException) {
                when (e.code()) {
                    401 -> MenuState.Gagal("Username atau password salah.")
                    404 -> MenuState.Gagal("Alamat API tidak ditemukan.")
                    else -> MenuState.Gagal("Gangguan server (kode ${e.code()}).")
                }
            } catch (e: IOException) {
                MenuState.Gagal("Tidak bisa terhubung. Periksa koneksi internet.")
            }
        }
    }
}