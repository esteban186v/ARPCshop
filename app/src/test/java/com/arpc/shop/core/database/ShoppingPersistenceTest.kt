package com.arpc.shop.core.database

import com.arpc.shop.core.repository.ShoppingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingPersistenceTest {

    private class FakeShoppingRepository : ShoppingRepository {
        private val shoppingItems = MutableStateFlow<List<ShoppingItemEntity>>(emptyList())
        private val stockItems = MutableStateFlow<List<StockItemEntity>>(emptyList())
        private val adjustmentsMap = mutableMapOf<String, MutableList<StockAdjustmentEntity>>()
        private val stores = MutableStateFlow<List<StoreEntity>>(emptyList())
        private val prices = MutableStateFlow<List<PriceObservationEntity>>(emptyList())
        private val ingredientUrls = MutableStateFlow<List<IngredientStoreUrlEntity>>(emptyList())

        override fun getShoppingItems(): Flow<List<ShoppingItemEntity>> = shoppingItems

        override suspend fun saveShoppingItems(items: List<ShoppingItemEntity>) {
            shoppingItems.value = items
        }

        override suspend fun updatePurchasedStatus(id: String, isPurchased: Boolean) {
            shoppingItems.value = shoppingItems.value.map {
                if (it.id == id) it.copy(isPurchased = isPurchased) else it
            }
        }

        override suspend fun clearShoppingList() {
            shoppingItems.value = emptyList()
        }

        override suspend fun replaceGeneratedShoppingItems(items: List<ShoppingItemEntity>) {
            shoppingItems.value = shoppingItems.value.filterNot { it.id.startsWith("generated:") } +
                items
        }

        override fun getStockItems(): Flow<List<StockItemEntity>> = stockItems

        override suspend fun saveStockItem(item: StockItemEntity) {
            stockItems.value = stockItems.value + item
        }

        override suspend fun updateStockQuantity(id: String, newStock: Double) {
            stockItems.value = stockItems.value.map {
                if (it.id == id) it.copy(currentStock = newStock) else it
            }
        }

        override suspend fun updateStockMinThreshold(id: String, minThreshold: Double) {
            stockItems.value = stockItems.value.map {
                if (it.id == id) it.copy(minThreshold = minThreshold) else it
            }
        }

        override suspend fun getAdjustments(stockItemId: String): List<StockAdjustmentEntity> {
            return adjustmentsMap[stockItemId] ?: emptyList()
        }

        override suspend fun addAdjustment(adjustment: StockAdjustmentEntity) {
            val list = adjustmentsMap.getOrPut(adjustment.stockItemId) { mutableListOf() }
            list.add(adjustment)
        }

        override suspend fun revertAdjustment(
            adjustmentId: String,
            stockItemId: String,
            currentStock: Double,
            amountToRevert: Double
        ) {
            val list = adjustmentsMap[stockItemId]
            list?.removeAll { it.id == adjustmentId }
            val newStock = (currentStock - amountToRevert).coerceAtLeast(0.0)
            updateStockQuantity(stockItemId, newStock)
        }

        override fun getStores(): Flow<List<StoreEntity>> = stores

        override suspend fun addStore(store: StoreEntity) {
            stores.value = stores.value + store
        }

        override fun getPriceObservations(): Flow<List<PriceObservationEntity>> = prices

        override suspend fun addPriceObservation(price: PriceObservationEntity) {
            prices.value = prices.value + price
        }

        override fun getConversions(): Flow<List<UnitConversionEntity>> = MutableStateFlow(emptyList())

        override fun getUrlsForIngredientFlow(ingredientId: Long): Flow<List<IngredientStoreUrlEntity>> = ingredientUrls

        override suspend fun addIngredientStoreUrl(urlEntity: IngredientStoreUrlEntity): Long {
            ingredientUrls.value = ingredientUrls.value + urlEntity
            return urlEntity.id
        }

        override suspend fun deleteIngredientStoreUrl(id: Long) {
            ingredientUrls.value = ingredientUrls.value.filterNot { it.id == id }
        }
    }

    @Test
    fun shoppingItems_persistAndTogglePurchased() = runBlocking {
        val repository = FakeShoppingRepository()
        val item = ShoppingItemEntity(
            id = "shop_1",
            ingredientName = "Harina",
            quantity = "1",
            unit = "kg",
            isPurchased = false
        )
        repository.saveShoppingItems(listOf(item))

        var items = repository.getShoppingItems().first()
        assertEquals(1, items.size)
        assertEquals(false, items[0].isPurchased)

        repository.updatePurchasedStatus("shop_1", true)
        items = repository.getShoppingItems().first()
        assertEquals(true, items[0].isPurchased)
    }

    @Test
    fun stockItemsAndAdjustments_persistAndRevert() = runBlocking {
        val repository = FakeShoppingRepository()
        val stockItem = StockItemEntity(
            id = "st_1",
            ingredientName = "Leche",
            currentStock = 3.0,
            unit = "l",
            minThreshold = 1.0
        )
        repository.saveStockItem(stockItem)

        val adjustment = StockAdjustmentEntity(
            id = "adj_1",
            stockItemId = "st_1",
            amount = 1.5,
            origin = "Compra semanal",
            dateTimestamp = System.currentTimeMillis()
        )
        repository.addAdjustment(adjustment)

        val adjustments = repository.getAdjustments("st_1")
        assertEquals(1, adjustments.size)
        assertEquals("Compra semanal", adjustments[0].origin)

        // Revert adjustment
        repository.revertAdjustment("adj_1", "st_1", 3.0, 1.5)

        val remainingAdjustments = repository.getAdjustments("st_1")
        assertTrue(remainingAdjustments.isEmpty())

        val stocks = repository.getStockItems().first()
        assertEquals(1.5, stocks[0].currentStock, 0.01)
    }

    @Test
    fun priceObservations_persistStoresAndPrices() = runBlocking {
        val repository = FakeShoppingRepository()
        val store = StoreEntity(
            id = "store_1",
            name = "Mercadona",
            region = "ES-MD",
            url = "https://www.mercadona.es"
        )
        repository.addStore(store)

        val price = PriceObservationEntity(
            id = "price_1",
            ingredientName = "Aceite de Oliva",
            storeName = "Mercadona",
            productUrl = "https://www.mercadona.es/producto/123",
            price = 8.50,
            currency = "EUR",
            observedAt = System.currentTimeMillis(),
            isManual = true
        )
        repository.addPriceObservation(price)

        val stores = repository.getStores().first()
        assertEquals(1, stores.size)
        assertEquals("Mercadona", stores[0].name)

        val prices = repository.getPriceObservations().first()
        assertEquals(1, prices.size)
        assertEquals(8.50, prices[0].price, 0.01)
        assertTrue(prices[0].isManual)
    }
}
