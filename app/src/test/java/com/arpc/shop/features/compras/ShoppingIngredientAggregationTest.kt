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
    fun standardUnitWithoutCanonicalUnitAggregatesInFamilyBase() {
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
        assertFalse(result[0].isConflict)
        assertEquals("Sal", result[0].name)
        assertEquals(100.0, result[0].quantity, 0.0001)
        assertEquals("g", result[0].unit)
    }

    @Test
    fun legacyCanonicalUnidadDoesNotBlockGramsAggregation() {
        // Los ingredientes creados antes de existir unidad canónica tienen "unidad" por defecto.
        val amounts = listOf(
            ShoppingIngredientAmount(ingredientId = 1L, name = "Harina", quantity = "500", unit = "g", canonicalUnit = "unidad"),
            ShoppingIngredientAmount(ingredientId = 1L, name = "Harina", quantity = "1", unit = "kg", canonicalUnit = "unidad")
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertFalse(result[0].isConflict)
        assertEquals(1500.0, result[0].quantity, 0.0001)
        assertEquals("g", result[0].unit)
    }

    @Test
    fun litresAndMillilitresAggregateInMillilitres() {
        val amounts = listOf(
            ShoppingIngredientAmount(ingredientId = 3L, name = "Leche", quantity = "500", unit = "ml", canonicalUnit = "ml"),
            ShoppingIngredientAmount(ingredientId = 3L, name = "Leche", quantity = "1", unit = "l", canonicalUnit = "ml"),
            ShoppingIngredientAmount(ingredientId = 3L, name = "Leche", quantity = "1", unit = "l", canonicalUnit = "ml")
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertEquals(2500.0, result[0].quantity, 0.0001)
        assertEquals("ml", result[0].unit)
    }

    @Test
    fun ingredientSpecificConversionAllowsCountingUnitsInGrams() {
        val specific = conversions + UnitConversionEntity(
            id = 9,
            fromUnit = "unidad",
            toUnit = "g",
            factor = 150.0,
            ingredientId = 7L
        )
        val amounts = listOf(
            ShoppingIngredientAmount(ingredientId = 7L, name = "Cebolla", quantity = "2", unit = "unidad", canonicalUnit = "unidad"),
            ShoppingIngredientAmount(ingredientId = 7L, name = "Cebolla", quantity = "100", unit = "g", canonicalUnit = "unidad")
        )

        val result = aggregateShoppingIngredients(amounts, specific)

        assertEquals(1, result.size)
        assertFalse(result[0].isConflict)
        assertEquals(400.0, result[0].quantity, 0.0001)
        assertEquals("g", result[0].unit)
    }

    @Test
    fun countableIngredientsStayInUnits() {
        val amounts = listOf(
            ShoppingIngredientAmount(ingredientId = 8L, name = "Huevo", quantity = "2", unit = "unidad", canonicalUnit = "unidad"),
            ShoppingIngredientAmount(ingredientId = 8L, name = "Huevo", quantity = "1", unit = "docena", canonicalUnit = "unidad")
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertEquals(14.0, result[0].quantity, 0.0001)
        assertEquals("unidad", result[0].unit)
    }

    @Test
    fun parsesCommaDecimalsAndSkipsInvalidOrIncompleteAmounts() {
        val amounts = listOf(
            ShoppingIngredientAmount(
                name = "Arroz",
                quantity = "0,5",
                unit = "kg",
                canonicalUnit = "g"
            ),
            ShoppingIngredientAmount(
                name = "Arroz",
                quantity = "1.25",
                unit = "kg",
                canonicalUnit = "g"
            )
        )

        val result = aggregateShoppingIngredients(amounts, conversions)

        assertEquals(1, result.size)
        assertEquals("Arroz", result.single().name)
        assertEquals(1750.0, result.single().quantity, 0.0001)
        assertEquals("g", result.single().unit)
    }
}
