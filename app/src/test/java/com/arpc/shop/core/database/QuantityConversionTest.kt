package com.arpc.shop.core.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuantityConversionTest {

    private val universalConversions = listOf(
        UnitConversionEntity(id = 1, fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 2, fromUnit = "g", toUnit = "g", factor = 1.0, ingredientId = null),
        UnitConversionEntity(id = 3, fromUnit = "mg", toUnit = "g", factor = 0.001, ingredientId = null),
        UnitConversionEntity(id = 4, fromUnit = "l", toUnit = "ml", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 5, fromUnit = "ml", toUnit = "ml", factor = 1.0, ingredientId = null),
        UnitConversionEntity(id = 6, fromUnit = "unidad", toUnit = "unidad", factor = 1.0, ingredientId = null)
    )

    @Test
    fun convertToCanonical_convertsKgToGramsAndLitersToMilliliters() {
        val convertedGrams = convertToCanonical(
            quantity = 1.5,
            fromUnit = "kg",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )
        assertEquals(1500.0, convertedGrams!!, 0.0001)

        val convertedMl = convertToCanonical(
            quantity = 0.75,
            fromUnit = "l",
            canonicalUnit = "ml",
            conversions = universalConversions,
            ingredientId = null
        )
        assertEquals(750.0, convertedMl!!, 0.0001)
    }

    @Test
    fun convertToCanonical_ingredientSpecificConversionOverridesUniversal() {
        val specificConversions = universalConversions + listOf(
            // Specific conversion for ingredient #42: 1 taza = 250 g
            UnitConversionEntity(id = 10, fromUnit = "taza", toUnit = "g", factor = 250.0, ingredientId = 42L)
        )

        val convertedSpecific = convertToCanonical(
            quantity = 2.0,
            fromUnit = "taza",
            canonicalUnit = "g",
            conversions = specificConversions,
            ingredientId = 42L
        )
        assertEquals(500.0, convertedSpecific!!, 0.0001)
    }

    @Test
    fun convertToCanonical_returnsNullWhenNoConversionPathExists() {
        val converted = convertToCanonical(
            quantity = 2.0,
            fromUnit = "cucharada",
            canonicalUnit = "g",
            conversions = universalConversions,
            ingredientId = null
        )
        assertNull(converted)
    }
}
