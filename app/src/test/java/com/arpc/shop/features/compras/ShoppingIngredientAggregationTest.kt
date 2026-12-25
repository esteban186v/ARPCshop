package com.arpc.shop.features.compras

import com.arpc.shop.core.database.UnitConversionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingIngredientAggregationTest {

    private val conversions = listOf(
        UnitConversionEntity(id = 1, fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 2, fromUnit = "g", toUnit = "g", factor = 1.0, ingredientId = null),
        UnitConversionEntity(id = 3, fromUnit = "l", toUnit = "ml", factor = 1000.0, ingredientId = null),
        UnitConversionEntity(id = 4, fromUnit = "ml", toUnit = "ml", factor = 1.0, ingredientId = null)
    )

    @Test
    fun aggregates200gAnd1kgWithCanonicalUnitGramsTo1200g() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                ingredientId = 10L,
                name = "Harina",
                quantity = "200",
                unit = "g",
                canonicalUnit = "g"
            ),
            ShoppingIngredientAmount(
                ingredientId = 10L,
                name = "Harina",
                quantity = "1",
                unit = "kg",
                canonicalUnit = "g"
            )
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertEquals("Harina", result[0].name)
        assertEquals(1200.0, result[0].quantity, 0.0001)
        assertEquals("g", result[0].unit)
        assertEquals(10L, result[0].ingredientId)
        assertFalse(result[0].isConflict)
    }

    @Test
    fun nonConvertibleUnitProducesConflictAndIsNotSummed() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                ingredientId = 10L,
                name = "Harina",
                quantity = "200",
                unit = "g",
                canonicalUnit = "g"
            ),
            ShoppingIngredientAmount(
                ingredientId = 10L,
                name = "Harina",
                quantity = "2",
                unit = "taza",
                canonicalUnit = "g"
            )
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(2, result.size)

        val validGroup = result.first { !it.isConflict }
        assertEquals("Harina", validGroup.name)
        assertEquals(200.0, validGroup.quantity, 0.0001)

        val conflictItem = result.first { it.isConflict }
        assertEquals("Harina", conflictItem.name)
        assertEquals("taza", conflictItem.unit)
        assertTrue(conflictItem.isConflict)
    }

    @Test
    fun sameIngredientIdWithDifferentNamesAggregatesIntoSingleGroup() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                ingredientId = 5L,
                name = "Tomate Triturado",
                quantity = "500",
                unit = "g",
                canonicalUnit = "g"
            ),
            ShoppingIngredientAmount(
                ingredientId = 5L,
                name = "Tomate en lata",
                quantity = "1",
                unit = "kg",
                canonicalUnit = "g"
            )
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertEquals(1500.0, result[0].quantity, 0.0001)
        assertEquals(5L, result[0].ingredientId)
    }

    @Test
    fun absentCanonicalUnitProducesConflict() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                ingredientId = 1L,
                name = "Sal",
                quantity = "100",
                unit = "g",
                canonicalUnit = null
            )
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertTrue(result[0].isConflict)
        assertEquals("Sal", result[0].name)
    }

    @Test
    fun parsesCommaDecimalsAndSkipsInvalidOrIncompleteAmounts() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                name = "Arroz",
                quantity = "0,5",
                unit = "kg",
                canonicalUnit = "kg"
            ),
            ShoppingIngredientAmount(
                name = "Arroz",
                quantity = "1.25",
                unit = "kg",
                canonicalUnit = "kg"
            )
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertEquals("Arroz", result.single().name)
        assertEquals(1.75, result.single().quantity, 0.0001)
    }

    @Test
    fun sameIngredientId_differentNames_groupAsOne() {
        val localConversions = listOf(
            UnitConversionEntity(fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null)
        )
        val amounts = listOf(
            ShoppingIngredientAmount(
                name = "Arroz", quantity = "200", unit = "g",
                ingredientId = 7L, canonicalUnit = "g"
            ),
            ShoppingIngredientAmount(
                name = "arroz blanco", quantity = "1", unit = "kg",
                ingredientId = 7L, canonicalUnit = "g"
            )
        )

        val result = aggregateShoppingIngredients(amounts, localConversions)

        assertEquals(1, result.size)
        assertEquals(1200.0, result[0].quantity, 0.001)
        assertEquals(7L, result[0].ingredientId)
        assertFalse(result[0].isConflict)
    }

    @Test
    fun missingCanonicalUnit_producesConflict() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                name = "Aceite", quantity = "2", unit = "cucharadas",
                ingredientId = 9L, canonicalUnit = null
            )
        )

        val result = aggregateShoppingIngredients(amounts, emptyList())

        assertEquals(1, result.size)
        assertTrue(result[0].isConflict)
    }

    @Test
    fun nonConvertibleUnit_isNotSummedIntoGroup() {
        val localConversions = listOf(
            UnitConversionEntity(fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null)
        )
        val amounts = listOf(
            ShoppingIngredientAmount(
                name = "Harina", quantity = "1", unit = "kg",
                ingredientId = 3L, canonicalUnit = "g"
            ),
            ShoppingIngredientAmount(
                name = "Harina", quantity = "2", unit = "tazas",
                ingredientId = 3L, canonicalUnit = "g"
            )
        )

        val result = aggregateShoppingIngredients(amounts, localConversions)

        val ok = result.filter { !it.isConflict }
        val bad = result.filter { it.isConflict }
        assertEquals(1, ok.size)
        assertEquals(1000.0, ok[0].quantity, 0.001)
        assertEquals(1, bad.size)
        assertEquals("tazas", bad[0].unit)
    }
}
