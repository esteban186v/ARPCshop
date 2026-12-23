package com.arpc.shop.features.compras

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingIngredientAggregationTest {

    @Test
    fun aggregatesMatchingIngredientAndUnitCaseInsensitively() {
        val result = aggregateShoppingIngredients(
            listOf(
                ShoppingIngredientAmount("Tomate", "2", "kg"),
                ShoppingIngredientAmount(" tomate ", "1.5", "KG"),
                ShoppingIngredientAmount("Tomate", "3", "unidad")
            )
        )

        assertEquals(2, result.size)
        assertEquals("Tomate", result[0].name)
        assertEquals(3.5, result[0].quantity, 0.0001)
        assertEquals("kg", result[0].unit)
        assertEquals(3.0, result[1].quantity, 0.0001)
    }

    @Test
    fun parsesCommaDecimalsAndSkipsInvalidOrIncompleteAmounts() {
        val result = aggregateShoppingIngredients(
            listOf(
                ShoppingIngredientAmount("Arroz", "0,5", "kg"),
                ShoppingIngredientAmount("Arroz", "1.25", "kg"),
                ShoppingIngredientAmount("Arroz", "a gusto", "kg"),
                ShoppingIngredientAmount("", "2", "kg"),
                ShoppingIngredientAmount("Sal", "2", " ")
            )
        )

        assertEquals(1, result.size)
        assertEquals("Arroz", result.single().name)
        assertEquals(1.75, result.single().quantity, 0.0001)
    }

    @Test
    fun returnsEmptyListWhenNoValidAmountsExist() {
        assertTrue(
            aggregateShoppingIngredients(
                listOf(ShoppingIngredientAmount("Harina", "NaN", "kg"))
            ).isEmpty()
        )
    }
}
