package com.arpc.shop.features.home

import com.arpc.shop.core.database.StockItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeStockStateTest {

    @Test
    fun stockWithoutConfiguredMinimumNeverRaisesAlerts() {
        val items = listOf(
            StockItemEntity(id = "s1", ingredientName = "Leche", currentStock = 0.5, unit = "l", minThreshold = 0.0),
            StockItemEntity(id = "s2", ingredientName = "Arroz", currentStock = 0.0, unit = "kg", minThreshold = 0.0)
        )

        val state = buildHomeStockState(items)

        assertEquals(2, state.totalItems)
        assertTrue(state.alerts.isEmpty())
        assertEquals(2, state.withoutMinimum)
    }

    @Test
    fun onlyItemsBelowTheirConfiguredMinimumAreAlerted() {
        val items = listOf(
            StockItemEntity(id = "s1", ingredientName = "Leche", currentStock = 0.5, unit = "l", minThreshold = 2.0),
            StockItemEntity(id = "s2", ingredientName = "Arroz", currentStock = 3.0, unit = "kg", minThreshold = 1.0),
            StockItemEntity(id = "s3", ingredientName = "Sal", currentStock = 0.0, unit = "g", minThreshold = 0.0)
        )

        val state = buildHomeStockState(items)

        assertEquals(3, state.totalItems)
        assertEquals(1, state.alerts.size)
        assertEquals("Leche", state.alerts.first().name)
        assertEquals(0.5, state.alerts.first().currentStock, 0.0001)
        assertEquals(2.0, state.alerts.first().minThreshold, 0.0001)
        assertEquals(1, state.withoutMinimum)
    }

    @Test
    fun stockExactlyAtTheMinimumIsNotBelowIt() {
        val items = listOf(
            StockItemEntity(id = "s1", ingredientName = "Leche", currentStock = 2.0, unit = "l", minThreshold = 2.0)
        )

        val state = buildHomeStockState(items)

        assertTrue(state.alerts.isEmpty())
    }
}
