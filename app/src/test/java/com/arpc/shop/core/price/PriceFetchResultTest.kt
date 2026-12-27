package com.arpc.shop.core.price

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.UnitConversionEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceFetchResultTest {

    private val universalConversions = listOf(
        UnitConversionEntity(id = 1, fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 2, fromUnit = "g", toUnit = "g", factor = 1.0, ingredientId = null)
    )

    @Test
    fun applyFetchResult_successUpdatesPriceCurrencyUnitPriceAndOkStatus() {
        val existing = IngredientStoreUrlEntity(
            id = 1L,
            ingredientId = 10L,
            storeId = "hiperdino",
            url = "https://www.hiperdino.es/p/1kg",
            packageQuantity = 1.0,
            packageUnit = "kg",
            lastPrice = null,
            lastUnitPrice = null
        )

        val updated = applyFetchResult(
            existing = existing,
            outcome = FetchOutcome.Success(price = 2.50, currency = "EUR"),
            canonicalUnit = "g",
            conversions = universalConversions,
            now = 5000L
        )

        assertEquals(2.50, updated.lastPrice!!, 0.001)
        assertEquals(0.0025, updated.lastUnitPrice!!, 0.0001)
        assertEquals("EUR", updated.currency)
        assertEquals(5000L, updated.lastCheckedAt)
        assertEquals("OK", updated.lastStatus)
        assertEquals("", updated.lastError)
    }

    @Test
    fun applyFetchResult_failureConservesPreviousPricesAndSetsErrorStatus() {
        val existing = IngredientStoreUrlEntity(
            id = 2L,
            ingredientId = 10L,
            storeId = "hiperdino",
            url = "https://www.hiperdino.es/p/1kg",
            packageQuantity = 1.0,
            packageUnit = "kg",
            lastPrice = 2.50,
            lastUnitPrice = 0.0025,
            currency = "EUR"
        )

        val updated = applyFetchResult(
            existing = existing,
            outcome = FetchOutcome.Failure("HTTP 500 Server Error"),
            canonicalUnit = "g",
            conversions = universalConversions,
            now = 6000L
        )

        // Previous prices MUST be conserved!
        assertEquals(2.50, updated.lastPrice!!, 0.001)
        assertEquals(0.0025, updated.lastUnitPrice!!, 0.0001)
        assertEquals("EUR", updated.currency)
        assertEquals(6000L, updated.lastCheckedAt)
        assertEquals("ERROR", updated.lastStatus)
        assertEquals("HTTP 500 Server Error", updated.lastError)
    }

    @Test
    fun applyFetchResult_notFoundConservesPreviousPricesAndSetsNotFoundStatus() {
        val existing = IngredientStoreUrlEntity(
            id = 3L,
            ingredientId = 10L,
            storeId = "hiperdino",
            url = "https://www.hiperdino.es/p/1kg",
            packageQuantity = 1.0,
            packageUnit = "kg",
            lastPrice = 3.00,
            lastUnitPrice = 0.0030,
            currency = "EUR"
        )

        val updated = applyFetchResult(
            existing = existing,
            outcome = FetchOutcome.NotFound,
            canonicalUnit = "g",
            conversions = universalConversions,
            now = 7000L
        )

        // Previous prices MUST be conserved!
        assertEquals(3.00, updated.lastPrice!!, 0.001)
        assertEquals(0.0030, updated.lastUnitPrice!!, 0.0001)
        assertEquals("EUR", updated.currency)
        assertEquals(7000L, updated.lastCheckedAt)
        assertEquals("NOT_FOUND", updated.lastStatus)
        assertEquals("Página no encontrada (HTTP 404)", updated.lastError)
    }
}
