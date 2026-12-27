package com.arpc.shop.features.compras

import com.arpc.shop.core.database.UnitConversionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitPriceCalculationTest {

    private val universalConversions = listOf(
        UnitConversionEntity(id = 1, fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 2, fromUnit = "g", toUnit = "g", factor = 1.0, ingredientId = null),
        UnitConversionEntity(id = 3, fromUnit = "l", toUnit = "ml", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 4, fromUnit = "ml", toUnit = "ml", factor = 1.0, ingredientId = null)
    )

    @Test
    fun computeUnitPrice_converts1kgPackageAt2EurosTo0002PerGram() {
        val unitPrice = computeUnitPrice(
            price = 2.00,
            packageQuantity = 1.0,
            packageUnit = "kg",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )

        assertEquals(0.002, unitPrice!!, 0.00001)
    }

    @Test
    fun computeUnitPrice_cheaperPackage500gIsMoreExpensivePerUnitThan1kgPackage() {
        // 500g package at 1.20 EUR => 0.0024 EUR/g
        val unitPrice500g = computeUnitPrice(
            price = 1.20,
            packageQuantity = 500.0,
            packageUnit = "g",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )

        // 1kg package at 2.00 EUR => 0.0020 EUR/g
        val unitPrice1kg = computeUnitPrice(
            price = 2.00,
            packageQuantity = 1.0,
            packageUnit = "kg",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )

        assertEquals(0.0024, unitPrice500g!!, 0.00001)
        assertEquals(0.0020, unitPrice1kg!!, 0.00001)
        // Verify 500g package is cheaper overall (1.20 < 2.00) but MORE expensive per unit (0.0024 > 0.0020)
        assertTrue(unitPrice500g > unitPrice1kg)
    }

    @Test
    fun computeUnitPrice_returnsNullWhenPackageQuantityIsZeroOrNegative() {
        val zeroQty = computeUnitPrice(
            price = 2.00,
            packageQuantity = 0.0,
            packageUnit = "kg",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )
        assertNull(zeroQty)

        val negQty = computeUnitPrice(
            price = 2.00,
            packageQuantity = -1.0,
            packageUnit = "kg",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )
        assertNull(negQty)
    }

    @Test
    fun computeUnitPrice_returnsNullWhenUnitHasNoConversionPath() {
        val unitPrice = computeUnitPrice(
            price = 2.00,
            packageQuantity = 2.0,
            packageUnit = "tazas",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )
        assertNull(unitPrice)
    }
}
