package com.example.aplikasirestoran.network

import com.example.aplikasirestoran.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("menu.php")
    suspend fun getMenu(): MenuResponse

    @POST("pesanan.php")
    suspend fun buatPesanan(
        @Header("Idempotency-Key") kunci: String,
        @Body body: PesananRequest
    ): Response<DetailResponse>

    @GET("pesanan.php")
    suspend fun getPesanan(@Query("sebelum") sebelum: String? = null): DaftarResponse

    @GET("pesanan.php")
    suspend fun getDetail(@Query("id") id: String): DetailResponse

    @PATCH("pesanan.php")
    suspend fun updateStatus(
        @Query("id") id: String,
        @Body body: StatusRequest
    ): DetailResponse
}