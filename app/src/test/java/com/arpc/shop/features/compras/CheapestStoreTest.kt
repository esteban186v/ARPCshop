package com.arpc.shop.features.compras

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CheapestStoreTest {

    @Test
    fun cheapestOption_choosesPackageWithLowestUnitPriceNotLowestTotalPrice() {
        // Option A: 500g package at 1.20 EUR => unit price = 0.0024 EUR/g
        val optionA = IngredientStoreUrlEntity(
            id = 1L,
            ingredientId = 10L,
            storeId = "hiperdino",
            url = "https://www.hiperdino.es/p/500g",
            packageQuantity = 500.0,
            packageUnit = "g",
            lastPrice = 1.20,
            lastUnitPrice = 0.0024
        )

        // Option B: 1kg package at 2.00 EUR => unit price = 0.0020 EUR/g
        val optionB = IngredientStoreUrlEntity(
            id = 2L,
            ingredientId = 10L,
            storeId = "mercadona",
            url = "https://tienda.mercadona.es/p/1kg",
            packageQuantity = 1.0,
            packageUnit = "kg",
            lastPrice = 2.00,
            lastUnitPrice = 0.0020
        )

        val cheapest = cheapestOption(listOf(optionA, optionB))

        // 1kg package at 2.00 EUR (0.0020 EUR/g) wins over 500g package at 1.20 EUR (0.0024 EUR/g)
        assertEquals(2L, cheapest!!.id)
        assertEquals("mercadona", cheapest.storeId)
        assertEquals(0.0020, cheapest.lastUnitPrice!!, 0.0001)
    }

    @Test
    fun cheapestOption_returnsNullIfNoOptionsHaveLastUnitPrice() {
        val optionWithoutUnitPrice = IngredientStoreUrlEntity(
            id = 1L,
            ingredientId = 10L,
            storeId = "store_1",
            url = "https://super.com/p1",
            packageQuantity = 0.0,
            packageUnit = "g",
            lastPrice = 1.50,
            lastUnitPrice = null
        )

        val cheapest = cheapestOption(listOf(optionWithoutUnitPrice))
        assertNull(cheapest)
    }

    @Test
    fun cheapestOption_breaksTieUsingMostRecentLastCheckedAt() {
        val optionOld = IngredientStoreUrlEntity(
            id = 1L,
            ingredientId = 10L,
            storeId = "store_1",
            url = "https://super1.com/p1",
            packageQuantity = 1.0,
            packageUnit = "kg",
            lastPrice = 2.00,
            lastUnitPrice = 0.0020,
            lastCheckedAt = 1000L
        )

        val optionRecent = IngredientStoreUrlEntity(
            id = 2L,
            ingredientId = 10L,
            storeId = "store_2",
            url = "https://super2.com/p2",
            packageQuantity = 1.0,
            packageUnit = "kg",
            lastPrice = 2.00,
            lastUnitPrice = 0.0020,
            lastCheckedAt = 5000L
        )

        val cheapest = cheapestOption(listOf(optionOld, optionRecent))
        assertEquals(2L, cheapest!!.id)
        assertEquals(5000L, cheapest.lastCheckedAt)
    }
}
