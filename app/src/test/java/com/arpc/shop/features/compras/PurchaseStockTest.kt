package com.arpc.shop.features.compras

import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StockItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PurchaseStockTest {

    private fun shoppingItem(
        id: String = "generated:10:g",
        ingredientId: Long? = 10L,
        toBuy: Double = 800.0,
        unit: String = "g",
        min: Double = 0.0
    ) = ShoppingItemEntity(
        id = id,
        ingredientName = "Harina",
        quantity = toBuy.toString(),
        unit = unit,
        ingredientId = ingredientId,
        quantityValue = toBuy,
        minAtGeneration = min,
        toBuyQuantity = toBuy
    )

    @Test
    fun markingAsPurchasedCreatesStockWhenIngredientHasNone() {
        val change = planPurchaseStock(stock = null, item = shoppingItem(), conversions = emptyList(), now = 1000L)

        assertEquals("stock_10", change!!.stock.id)
        assertEquals(800.0, change.stock.currentStock, 0.0001)
        assertEquals("g", change.stock.unit)
        assertEquals(10L, change.stock.ingredientId)
        assertEquals("COMPRA", change.adjustment.origin)
        assertEquals(800.0, change.adjustment.amount, 0.0001)
    }

    @Test
    fun markingAsPurchasedAddsQuantityConvertedToStockUnit() {
        val stock = StockItemEntity(
            id = "stock_10",
            ingredientName = "Harina",
            currentStock = 1.0,
            unit = "kg",
            minThreshold = 0.0,
            ingredientId = 10L
        )

        val change = planPurchaseStock(stock = stock, item = shoppingItem(toBuy = 800.0, unit = "g"), conversions = emptyList(), now = 1000L)

        assertEquals("stock_10", change!!.stock.id)
        assertEquals(1.8, change.stock.currentStock, 0.0001)
        assertEquals("kg", change.stock.unit)
        assertEquals(0.8, change.adjustment.amount, 0.0001)
    }

    @Test
    fun unmarkingAsPurchasedSubtractsTheSameQuantity() {
        val stock = StockItemEntity(
            id = "stock_10",
            ingredientName = "Harina",
            currentStock = 1800.0,
            unit = "g",
            ingredientId = 10L
        )

        val change = planPurchaseRevert(stock = stock, item = shoppingItem(toBuy = 800.0), conversions = emptyList(), now = 1000L)

        assertEquals(1000.0, change!!.stock.currentStock, 0.0001)
        assertEquals(-800.0, change.adjustment.amount, 0.0001)
        assertEquals("COMPRA ANULADA", change.adjustment.origin)
    }

    @Test
    fun revertNeverGoesBelowZero() {
        val stock = StockItemEntity(
            id = "stock_10",
            ingredientName = "Harina",
            currentStock = 100.0,
            unit = "g",
            ingredientId = 10L
        )

        val change = planPurchaseRevert(stock = stock, item = shoppingItem(toBuy = 800.0), conversions = emptyList(), now = 1000L)

        assertEquals(0.0, change!!.stock.currentStock, 0.0001)
    }

    @Test
    fun conflictItemsNeverTouchStock() {
        val item = shoppingItem(id = "generated:conflict:10:g:0")

        assertNull(planPurchaseStock(null, item, emptyList(), 1000L))
        assertNull(planPurchaseRevert(null, item, emptyList(), 1000L))
    }

    @Test
    fun itemsWithNothingToBuyAreIgnored() {
        val item = shoppingItem(toBuy = 0.0)

        assertNull(planPurchaseStock(null, item, emptyList(), 1000L))
    }

    @Test
    fun stockInUnitConvertsLegacyStockToFixedUnit() {
        val stock = StockItemEntity(
            id = "stock_10",
            ingredientName = "Harina",
            currentStock = 2.0,
            unit = "kg",
            ingredientId = 10L
        )

        assertEquals(2000.0, stockInUnit(stock, "g", emptyList(), 10L), 0.0001)
        assertEquals(0.0, stockInUnit(null, "g", emptyList(), 10L), 0.0001)
        assertEquals(0.0, stockInUnit(stock, "cucharadas", emptyList(), 10L), 0.0001)
    }
}
