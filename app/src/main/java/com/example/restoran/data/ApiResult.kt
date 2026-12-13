package com.example.restoran.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Ok<T>(val body: Wrapper<T>, val code: Int) : ApiResult<T>
    data class Fail(val message: String, val code: Int? = null) : ApiResult<Nothing>
}

suspend fun <T> apiCall(block: suspend () -> Response<Wrapper<T>>): ApiResult<T> = try {
    val res = block()
    val body = res.body()
    if (res.isSuccessful && body?.data != null) {
        ApiResult.Ok(body, res.code())
    } else if (res.isSuccessful) {
        ApiResult.Fail("Respons server tidak berisi data.")
    } else {
        val pesan = runCatching { JSONObject(res.errorBody()!!.string()).optString("pesan") }
            .getOrDefault("")
        val message = when (res.code()) {
            400 -> "Format permintaan salah."
            401 -> "Autentikasi gagal. Periksa username dan kata sandi."
            404 -> "ID pesanan atau jalur API tidak ditemukan."
            409 -> "Perubahan status tidak sesuai atau kunci pesanan bentrok."
            415 -> "Content-Type tidak sesuai."
            422 -> pesan.ifBlank { "Data yang dikirim tidak valid." }
            in 500..599 -> "Server sedang mengalami gangguan."
            else -> "Permintaan gagal (HTTP ${res.code()})."
        }
        if (res.code() >= 500) {
            Log.e("API", "${java.time.Instant.now()} HTTP ${res.code()} ${res.raw().request.url.encodedPath}")
        }
        ApiResult.Fail(message, res.code())
    }
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    ApiResult.Fail("Koneksi gagal. Periksa internet lalu coba lagi.")
} catch (e: Exception) {
    ApiResult.Fail("Respons server tidak dapat dibaca.")
}
