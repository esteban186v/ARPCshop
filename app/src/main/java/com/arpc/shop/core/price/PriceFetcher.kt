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

internal fun applyFetchResult(
    existing: IngredientStoreUrlEntity,
    outcome: FetchOutcome,
    canonicalUnit: String,
    conversions: List<UnitConversionEntity>,
    now: Long
): IngredientStoreUrlEntity {
    return when (outcome) {
        is FetchOutcome.Success -> {
            val computedUnit = computeUnitPrice(
                price = outcome.price,
                packageQuantity = existing.packageQuantity,
                packageUnit = existing.packageUnit,
                canonicalUnit = canonicalUnit,
                conversions = conversions,
                ingredientId = existing.ingredientId
            )
            existing.copy(
                lastPrice = outcome.price,
                lastUnitPrice = computedUnit,
                currency = outcome.currency,
                lastCheckedAt = now,
                lastStatus = "OK",
                lastError = ""
            )
        }
        is FetchOutcome.NotFound -> {
            existing.copy(
                lastCheckedAt = now,
                lastStatus = "NOT_FOUND",
                lastError = "Página no encontrada (HTTP 404)"
            )
        }
        is FetchOutcome.Failure -> {
            existing.copy(
                lastCheckedAt = now,
                lastStatus = "ERROR",
                lastError = outcome.message
            )
        }
    }
}

class PriceFetcher {

    private var lastFetchTimestamp: Long = 0L

    suspend fun fetchPriceForUrl(
        urlEntity: IngredientStoreUrlEntity,
        canonicalUnit: String,
        conversions: List<UnitConversionEntity>,
        forceRefresh: Boolean = false
    ): IngredientStoreUrlEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()

        if (!isAutomatable(urlEntity.url)) {
            return@withContext urlEntity.copy(
                lastStatus = "PENDING",
                lastError = "Tienda de precio manual. No automatizable."
            )
        }

        val lastCheck = urlEntity.lastCheckedAt ?: 0L
        if (!forceRefresh && (now - lastCheck) < 24 * 60 * 60 * 1000L) {
            return@withContext urlEntity
        }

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
                return@withContext applyFetchResult(
                    existing = urlEntity,
                    outcome = FetchOutcome.NotFound,
                    canonicalUnit = canonicalUnit,
                    conversions = conversions,
                    now = System.currentTimeMillis()
                )
            }
            if (responseCode != 200) {
                return@withContext applyFetchResult(
                    existing = urlEntity,
                    outcome = FetchOutcome.Failure("Error de servidor HTTP $responseCode"),
                    canonicalUnit = canonicalUnit,
                    conversions = conversions,
                    now = System.currentTimeMillis()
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
                applyFetchResult(
                    existing = urlEntity,
                    outcome = FetchOutcome.Success(reading.price, reading.currency, reading.packageHint),
                    canonicalUnit = canonicalUnit,
                    conversions = conversions,
                    now = System.currentTimeMillis()
                )
            } else {
                applyFetchResult(
                    existing = urlEntity,
                    outcome = FetchOutcome.Failure("No se pudo extraer el precio del contenido de la página"),
                    canonicalUnit = canonicalUnit,
                    conversions = conversions,
                    now = System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            applyFetchResult(
                existing = urlEntity,
                outcome = FetchOutcome.Failure(e.message ?: "Fallo de conexión"),
                canonicalUnit = canonicalUnit,
                conversions = conversions,
                now = System.currentTimeMillis()
            )
        }
    }
}
