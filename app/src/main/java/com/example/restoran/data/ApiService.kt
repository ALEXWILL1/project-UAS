package com.example.restoran.data

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("menu.php")
    suspend fun menu(): Response<Wrapper<List<Menu>>>

    @POST("pesanan.php")
    suspend fun create(@Header("Idempotency-Key") key: String, @Body body: NewOrder): Response<Wrapper<Order>>

    // Parameter bernilai null otomatis tidak dikirim
    @GET("pesanan.php")
    suspend fun orders(
        @Query("sebelum") sebelum: Long? = null,
        @Query("tanggal_awal") awal: String? = null,
        @Query("tanggal_akhir") akhir: String? = null
    ): Response<Wrapper<List<Order>>>

    @GET("pesanan.php")
    suspend fun detail(@Query("id") id: Long): Response<Wrapper<Order>>

    @PATCH("pesanan.php")
    suspend fun updateStatus(@Query("id") id: Long, @Body body: StatusBody): Response<Wrapper<Order>>
}
