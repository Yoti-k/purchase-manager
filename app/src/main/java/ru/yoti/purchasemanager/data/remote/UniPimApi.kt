package ru.yoti.purchasemanager.data.remote

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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
 * Поиск товара по EAN-13 через российский каталог uniPIM.
 *
 * Используется демонстрационный ключ сервиса:
 * регистрация не требуется; действует бесплатный тариф uniPIM.
 */
object UniPimApi {

    private const val API_URL = "https://unipim.ru/api/getData/"
    private const val DEMO_API_KEY = "sd\$%fdTY"
    fun findProduct(barcode: String): ProductLookupResult {
        if (!barcode.matches(Regex("\\d{13}"))) {
            throw IllegalArgumentException("Для поиска нужен штрих-код EAN-13 из 13 цифр.")
        }

        // Формируем пароль из демо-ключа и текущей даты по московскому времени.
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Europe/Moscow")
        }
        val moscowDate = dateFormat.format(Date())
        val password = md5(DEMO_API_KEY + moscowDate)

        // Логин Basic Auth пустой, пароль — вычисленный MD5.
        val credentials = Base64.encodeToString(
            (":" + password).toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        val requestJson = JSONObject()
            .put("barcodes", JSONArray().put(barcode))
            .toString()

        val connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 15000
            doOutput = true
            setRequestProperty("Authorization", "Basic $credentials")
            setRequestProperty("User-Agent", "unipim-api-client/1.0")
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            val encodedJson = URLEncoder.encode(requestJson, "UTF-8")
            connection.outputStream.use { output ->
                output.write(("JSON=" + encodedJson).toByteArray(Charsets.UTF_8))
            }

            val responseCode = connection.responseCode
            val responseStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val responseText = responseStream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (responseCode !in 200..299) {
                throw IOException("uniPIM вернул ошибку HTTP $responseCode: $responseText")
            }

            val json = JSONObject(responseText)
            if (!json.optBoolean("success", false)) {
                val message = json.optString("message")
                if (message.equals("Barcode not found", ignoreCase = true)) {
                    return ProductLookupResult.NotFound
                }
                throw IOException(message.ifBlank { "Не удалось получить данные из uniPIM." })
            }

            val products = json.optJSONObject("barcodes")
                ?: return ProductLookupResult.NotFound
            val productJson = products.optJSONObject(barcode)
                ?: return ProductLookupResult.NotFound

            val features = productJson.optJSONArray("features") ?: JSONArray()
            var manufacturer = ""
            var category = ""
            val featureLines = mutableListOf<String>()

            for (index in 0 until features.length()) {
                val feature = features.optJSONArray(index) ?: continue
                if (feature.length() < 2) continue

                val featureName = feature.optString(0).trim()
                val featureValue = feature.optString(1).trim()
                if (featureName.isBlank() || featureValue.isBlank()) continue

                featureLines.add("$featureName: $featureValue")

                when {
                    featureName.contains("производител", ignoreCase = true) ||
                        featureName.contains("бренд", ignoreCase = true) -> manufacturer = featureValue
                    featureName.contains("категор", ignoreCase = true) ||
                        featureName.contains("групп", ignoreCase = true) -> category = featureValue
                }
            }

            val name = productJson.optString("name").trim()
            if (name.isBlank()) return ProductLookupResult.NotFound

            val description = buildString {
                val baseDescription = productJson.optString("description").trim()
                if (baseDescription.isNotBlank()) append(baseDescription)
                if (featureLines.isNotEmpty()) {
                    if (isNotEmpty()) append("\n\n")
                    append(featureLines.joinToString("\n"))
                }
            }

            val images = productJson.optJSONArray("img") ?: JSONArray()
            val photoUrl = images.optString(0).takeIf { it.startsWith("https://") || it.startsWith("http://") }.orEmpty()

            return ProductLookupResult.Found(
                ApiProduct(
                    name = name,
                    manufacturer = manufacturer,
                    category = category,
                    description = description,
                    photoUrl = photoUrl
                )
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun md5(value: String): String {
        val digest = MessageDigest.getInstance("MD5")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    }
}