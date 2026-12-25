package com.arpc.shop.features.compras

import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingCalculationsTest {

    @Test
    fun computeToBuy_calculatesDifferenceBetweenNeededAndCurrent() {
        val toBuy = computeToBuy(needed = 1000.0, current = 200.0, min = 0.0)
        assertEquals(800.0, toBuy, 0.001)
    }

    @Test
    fun computeToBuy_respectsMinimumAsFloorEvenIfNeededIsZero() {
        val toBuy = computeToBuy(needed = 0.0, current = 100.0, min = 500.0)
        assertEquals(400.0, toBuy, 0.001)
    }

    @Test
    fun computeToBuy_neverReturnsNegativeValueWhenCurrentExceedsNeeded() {
        val toBuy = computeToBuy(needed = 100.0, current = 900.0, min = 0.0)
        assertEquals(0.0, toBuy, 0.001)
    }
}
