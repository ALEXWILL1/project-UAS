package com.example.restoran.data

import com.google.gson.annotations.SerializedName

data class Wrapper<T>(val data: T? = null, val sebelum_berikutnya: Long? = null)

data class Menu(
    val kode_makanan: String = "",
    val nama_makanan: String = "",
    val harga_rupiah: Long = 0
)

data class OrderItem(
    val kode_makanan: String? = null,
    val nama_makanan: String? = null,
    val jumlah_porsi: Int = 0,
    @SerializedName("harga_rupiah", alternate = ["harga_satuan_rupiah"])
    val harga_rupiah: Long? = null,
    @SerializedName("subtotal_rupiah", alternate = ["subtotal"])
    val subtotal_rupiah: Long? = null
)

data class Order(
    val id: Long = 0,
    val nomor_meja: Int? = null,
    val status: String? = null,
    val total_rupiah: Long? = null,
    val dibuat_pada: String? = null,
    @SerializedName("items", alternate = ["item"])
    val items: List<OrderItem>? = null
)

data class NewItem(val kode_makanan: String, val jumlah_porsi: Int)
data class NewOrder(val nomor_meja: Int, val items: List<NewItem>)
data class StatusBody(val status: String)
