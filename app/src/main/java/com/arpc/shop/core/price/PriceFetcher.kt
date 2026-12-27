package com.arpc.shop.core.price

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.features.compras.computeUnitPrice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

class PriceFetcher {

    private var lastFetchTimestamp: Long = 0L

    suspend fun fetchPriceForUrl(
        urlEntity: IngredientStoreUrlEntity,
        canonicalUnit: String,
        conversions: List<UnitConversionEntity>,
        forceRefresh: Boolean = false
    ): IngredientStoreUrlEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()

        // 1. Check if store URL is automatable
        if (!isAutomatable(urlEntity.url)) {
            return@withContext urlEntity.copy(
                lastStatus = "PENDING",
                lastError = "Tienda de precio manual. No automatizable."
            )
        }

        // 2. 24-hour Cache check
        val lastCheck = urlEntity.lastCheckedAt ?: 0L
        if (!forceRefresh && (now - lastCheck) < 24 * 60 * 60 * 1000L) {
            return@withContext urlEntity
        }

        // 3. Spacing of at least 1000 ms between network calls
        val elapsed = now - lastFetchTimestamp
        if (elapsed < 1000L) {
            delay(1000L - elapsed)
        }
        lastFetchTimestamp = System.currentTimeMillis()

        try {
            val connection = URL(urlEntity.url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "ARPCshop/1.0 (personal price check)")
            connection.setRequestProperty("Accept-Encoding", "gzip")

            val responseCode = connection.responseCode
            if (responseCode == 404) {
                return@withContext urlEntity.copy(
                    lastCheckedAt = System.currentTimeMillis(),
                    lastStatus = "NOT_FOUND",
                    lastError = "Página no encontrada (HTTP 404)"
                )
            }
            if (responseCode != 200) {
                return@withContext urlEntity.copy(
                    lastCheckedAt = System.currentTimeMillis(),
                    lastStatus = "ERROR",
                    lastError = "Error de servidor HTTP $responseCode"
                )
            }

            val inputStream = if ("gzip".equals(connection.contentEncoding, ignoreCase = true)) {
                GZIPInputStream(connection.inputStream)
            } else {
                connection.inputStream
            }

            val html = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { it.readText() }

            val reading = extractPrice(html)
            if (reading != null) {
                val computedUnit = computeUnitPrice(
                    price = reading.price,
                    packageQuantity = urlEntity.packageQuantity,
                    packageUnit = urlEntity.packageUnit,
                    canonicalUnit = canonicalUnit,
                    conversions = conversions,
                    ingredientId = urlEntity.ingredientId
                )

                urlEntity.copy(
                    lastPrice = reading.price,
                    lastUnitPrice = computedUnit,
                    currency = reading.currency,
                    lastCheckedAt = System.currentTimeMillis(),
                    lastStatus = "OK",
                    lastError = ""
                )
            } else {
                // Preserve last known price on extraction failure, record ERROR
                urlEntity.copy(
                    lastCheckedAt = System.currentTimeMillis(),
                    lastStatus = "ERROR",
                    lastError = "No se pudo extraer el precio del contenido de la página"
                )
            }
        } catch (e: Exception) {
            urlEntity.copy(
                lastCheckedAt = System.currentTimeMillis(),
                lastStatus = "ERROR",
                lastError = e.message ?: "Fallo de conexión"
            )
        }
    }
}
