package ru.yoti.purchasemanager.data.remote

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class ApiProduct(
    val name: String,
    val manufacturer: String,
    val category: String,
    val description: String
)

sealed class ProductLookupResult {
    data class Found(val product: ApiProduct) : ProductLookupResult()
    object NotFound : ProductLookupResult()
}

object OpenFoodFactsApi {

    fun findProduct(barcode: String): ProductLookupResult {
        val url = URL("https://world.openfoodfacts.org/api/v2/product/$barcode.json")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("User-Agent", "PurchaseManagerAndroid/1.0")
            setRequestProperty("Accept", "application/json")
        }

        try {
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw IOException("Сервер вернул ошибку: HTTP $responseCode")
            }

            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseText)

            if (json.optInt("status", 0) != 1) {
                return ProductLookupResult.NotFound
            }

            val productJson = json.optJSONObject("product") ?: return ProductLookupResult.NotFound
            val name = productJson.optString("product_name").trim()
            val manufacturer = productJson.optString("brands").trim()
            val category = productJson.optString("categories").trim()
            val description = productJson.optString("generic_name").trim()
                .ifBlank { productJson.optString("quantity").trim() }

            if (name.isBlank() && manufacturer.isBlank() && category.isBlank()) {
                return ProductLookupResult.NotFound
            }

            return ProductLookupResult.Found(
                ApiProduct(
                    name = name,
                    manufacturer = manufacturer,
                    category = category,
                    description = description
                )
            )
        } finally {
            connection.disconnect()
        }
    }
}
