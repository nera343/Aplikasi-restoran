package com.example.aplikasirestoran.model

// ---- Daftar pesanan (pesanan.php) ----
data class DaftarResponse(
    val data: List<PesananRingkas>,
    val sebelum_berikutnya: String?
)

data class PesananRingkas(
    val id: String,
    val nomor_meja: Int,
    val status: String,
    val dibuat_pada: String
)

// ---- Detail pesanan (pesanan.php?id=...) ----
data class DetailResponse(
    val data: Pesanan
)

data class Pesanan(
    val id: String,
    val nomor_meja: Int,
    val status: String,
    val dibuat_pada: String,
    val items: List<ItemPesanan>,
    val total_rupiah: Int
)

data class ItemPesanan(
    val kode_makanan: String,
    val nama_makanan: String,
    val harga_satuan_rupiah: Int,
    val jumlah_porsi: Int,
    val subtotal_rupiah: Int
)
// ---- Menu (menu.php) ----
data class MenuResponse(val data: List<Makanan>)

data class Makanan(
    val kode_makanan: String,
    val nama_makanan: String,
    val harga_rupiah: Int
)

// ---- Data yang dikirim ke server ----
data class PesananRequest(
    val nomor_meja: Int,
    val items: List<ItemRequest>
)

data class ItemRequest(
    val kode_makanan: String,
    val jumlah_porsi: Int
)

data class StatusRequest(val status: String)