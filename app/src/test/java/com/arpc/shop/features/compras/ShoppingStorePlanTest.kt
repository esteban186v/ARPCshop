package com.arpc.shop.features.compras

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StoreEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingStorePlanTest {

    private val stores = listOf(
        StoreEntity(id = "s1", name = "Tienda A", region = "Norte", url = "https://a.example"),
        StoreEntity(id = "s2", name = "Tienda B", region = "Sur", url = "https://b.example")
    )

    private fun item(
        id: String,
        name: String,
        ingredientId: Long?,
        toBuy: Double,
        unit: String = "g"
    ) = ShoppingItemEntity(
        id = id,
        ingredientName = name,
        quantity = toBuy.toString(),
        unit = unit,
        ingredientId = ingredientId,
        quantityValue = toBuy,
        toBuyQuantity = toBuy
    )

    private fun url(
        id: Long,
        ingredientId: Long,
        storeId: String,
        unitPrice: Double?
    ) = IngredientStoreUrlEntity(
        id = id,
        ingredientId = ingredientId,
        storeId = storeId,
        url = "https://example.com/p/$id",
        packageQuantity = 1.0,
        packageUnit = "g",
        lastUnitPrice = unitPrice,
        lastPrice = unitPrice
    )

    @Test
    fun assignsEachIngredientToItsCheapestStoreAndEstimatesCost() {
        val items = listOf(
            item("generated:10:g", "Harina", 10L, 800.0),
            item("generated:11:ml", "Leche", 11L, 1000.0, "ml")
        )
        val urls = listOf(
            url(1, 10L, "s1", 0.002),
            url(2, 11L, "s1", 0.001),
            url(3, 11L, "s2", 0.0008)
        )

        val plan = buildStorePlan(items, urls, stores)

        assertEquals(2, plan.size)
        val storeA = plan.first { it.storeName == "Tienda A" }
        val storeB = plan.first { it.storeName == "Tienda B" }
        assertEquals(listOf("Harina"), storeA.items.map { it.ingredientName })
        assertEquals(1.6, storeA.estimatedTotal, 0.0001)
        assertEquals(listOf("Leche"), storeB.items.map { it.ingredientName })
        assertEquals(0.8, storeB.estimatedTotal, 0.0001)
        assertTrue(storeA.hasPrices)
        assertTrue(storeB.hasPrices)
    }

    @Test
    fun excludesItemsThatNeedNoPurchaseAndConflicts() {
        val items = listOf(
            item("generated:10:g", "Harina", 10L, 0.0),
            item("generated:conflict:11:ml:0", "Leche", 11L, 500.0, "ml")
        )

        val plan = buildStorePlan(items, emptyList(), stores)

        assertTrue(plan.isEmpty())
    }

    @Test
    fun itemsWithoutPricedUrlAreGroupedApart() {
        val items = listOf(item("generated:12:g", "Pan", 12L, 300.0))
        val urls = listOf(url(1, 12L, "s1", null))

        val plan = buildStorePlan(items, urls, stores)

        assertEquals(1, plan.size)
        assertEquals(UNKNOWN_STORE_NAME, plan.first().storeName)
        assertFalse(plan.first().hasPrices)
        assertEquals(300.0, plan.first().items.first().toBuy, 0.0001)
    }

    @Test
    fun itemWithoutIngredientIdIsLeftOutOfStorePlan() {
        val items = listOf(item("generated:pan:g", "Pan", null, 300.0))
        val plan = buildStorePlan(items, emptyList(), stores)
        assertTrue(plan.isEmpty())
    }
}
