package ru.yoti.purchasemanager.data.remote

import android.content.Context
import ru.yoti.purchasemanager.R

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class ApiProduct(
    val name: String,
    val manufacturer: String,
    val category: String,
    val description: String,
    val photoUrl: String
)

sealed class ProductLookupResult {
    data class Found(val product: ApiProduct) : ProductLookupResult()
    object NotFound : ProductLookupResult()
}

/**
 * Поиск товара по штрих-коду через бесплатный API ProductGuru.
 * API не требует регистрации и ключа.
 */
object ProductGuruApi {

    private const val API_URL = "https://myproduct.guru/lookup/"

    fun findProduct(context: Context, barcode: String): ProductLookupResult {
        if (!barcode.matches(Regex("(\\d{8}|\\d{13})"))) {
            throw IllegalArgumentException(context.getString(R.string.api_barcode_invalid))
        }

        val connection = (URL("$API_URL$barcode.json").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "PurchaseManagerAndroid/1.0")
        }

        try {
            val responseCode = connection.responseCode
            val responseStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val responseText = responseStream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (responseCode == 404) {
                return ProductLookupResult.NotFound
            }
            if (responseCode == 400) {
                throw IllegalArgumentException(context.getString(R.string.api_barcode_invalid))
            }
            if (responseCode == 429) {
                throw IOException(context.getString(R.string.api_too_many_requests))
            }
            if (responseCode !in 200..299) {
                throw IOException(context.getString(R.string.api_http_error, responseCode))
            }

            val json = JSONObject(responseText)
            if (!json.optBoolean("found", json.has("name") && json.optString("name").isNotBlank())) {
                return ProductLookupResult.NotFound
            }

            val name = json.optString("name").trim()
            if (name.isBlank()) return ProductLookupResult.NotFound

            return ProductLookupResult.Found(
                ApiProduct(
                    name = name,
                    manufacturer = json.optString("brand").trim(),
                    category = json.optString("category_name").trim(),
                    description = "",
                    photoUrl = ""
                )
            )
        } finally {
            connection.disconnect()
        }
    }
}
