package com.arpc.shop.core.repository

import com.arpc.shop.core.database.IngredientStoreUrlDao
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.PriceObservationEntity
import com.arpc.shop.core.database.ShoppingDao
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StockAdjustmentEntity
import com.arpc.shop.core.database.StockItemEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.database.UnitConversionDao
import com.arpc.shop.core.database.UnitConversionEntity
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {
    fun getShoppingItems(): Flow<List<ShoppingItemEntity>>
    suspend fun saveShoppingItems(items: List<ShoppingItemEntity>)
    suspend fun updatePurchasedStatus(id: String, isPurchased: Boolean)
    suspend fun clearShoppingList()
    suspend fun replaceGeneratedShoppingItems(items: List<ShoppingItemEntity>)

    fun getStockItems(): Flow<List<StockItemEntity>>
    suspend fun saveStockItem(item: StockItemEntity)
    suspend fun updateStockQuantity(id: String, newStock: Double)
    suspend fun updateStockMinThreshold(id: String, minThreshold: Double)

    suspend fun getAdjustments(stockItemId: String): List<StockAdjustmentEntity>
    suspend fun addAdjustment(adjustment: StockAdjustmentEntity)
    suspend fun revertAdjustment(adjustmentId: String, stockItemId: String, currentStock: Double, amountToRevert: Double)

    fun getStores(): Flow<List<StoreEntity>>
    suspend fun addStore(store: StoreEntity)

    fun getPriceObservations(): Flow<List<PriceObservationEntity>>
    suspend fun addPriceObservation(price: PriceObservationEntity)

    fun getConversions(): Flow<List<UnitConversionEntity>>

    fun getUrlsForIngredientFlow(ingredientId: Long): Flow<List<IngredientStoreUrlEntity>>
    suspend fun addIngredientStoreUrl(urlEntity: IngredientStoreUrlEntity): Long
    suspend fun deleteIngredientStoreUrl(id: Long)

    /** Todas las URLs de producto registradas, para comparar precios entre tiendas. */
    fun getAllStoreUrls(): Flow<List<IngredientStoreUrlEntity>> = kotlinx.coroutines.flow.flowOf(emptyList())
    suspend fun getStoreUrls(): List<IngredientStoreUrlEntity> = emptyList()
    suspend fun saveIngredientStoreUrl(urlEntity: IngredientStoreUrlEntity): Long = 0L
}

class ShoppingRepositoryImpl(
    private val shoppingDao: ShoppingDao,
    private val unitConversionDao: UnitConversionDao,
    private val ingredientStoreUrlDao: IngredientStoreUrlDao? = null
) : ShoppingRepository {

    override fun getShoppingItems(): Flow<List<ShoppingItemEntity>> = shoppingDao.getAllShoppingItems()

    override suspend fun saveShoppingItems(items: List<ShoppingItemEntity>) {
        shoppingDao.insertAllShoppingItems(items)
    }

    override suspend fun updatePurchasedStatus(id: String, isPurchased: Boolean) {
        shoppingDao.updatePurchased(id, isPurchased)
    }

    override suspend fun clearShoppingList() {
        shoppingDao.clearShoppingItems()
    }

    override suspend fun replaceGeneratedShoppingItems(items: List<ShoppingItemEntity>) {
        shoppingDao.replaceGeneratedShoppingItems(items)
    }

    override fun getStockItems(): Flow<List<StockItemEntity>> = shoppingDao.getAllStockItems()

    override suspend fun saveStockItem(item: StockItemEntity) {
        shoppingDao.insertStockItem(item)
    }

    override suspend fun updateStockQuantity(id: String, newStock: Double) {
        shoppingDao.updateStockQuantity(id, newStock)
    }

    override suspend fun updateStockMinThreshold(id: String, minThreshold: Double) {
        shoppingDao.updateStockMinThreshold(id, minThreshold)
    }

    override suspend fun getAdjustments(stockItemId: String): List<StockAdjustmentEntity> {
        return shoppingDao.getAdjustmentsForStock(stockItemId)
    }

    override suspend fun addAdjustment(adjustment: StockAdjustmentEntity) {
        shoppingDao.insertAdjustment(adjustment)
    }

    override suspend fun revertAdjustment(
        adjustmentId: String,
        stockItemId: String,
        currentStock: Double,
        amountToRevert: Double
    ) {
        shoppingDao.deleteAdjustment(adjustmentId)
        val newStock = (currentStock - amountToRevert).coerceAtLeast(0.0)
        shoppingDao.updateStockQuantity(stockItemId, newStock)
    }

    override fun getStores(): Flow<List<StoreEntity>> = shoppingDao.getAllStores()

    override suspend fun addStore(store: StoreEntity) {
        shoppingDao.insertStore(store)
    }

    override fun getPriceObservations(): Flow<List<PriceObservationEntity>> = shoppingDao.getAllPriceObservations()

    override suspend fun addPriceObservation(price: PriceObservationEntity) {
        shoppingDao.insertPriceObservation(price)
    }

    override fun getConversions(): Flow<List<UnitConversionEntity>> = unitConversionDao.getAllConversionsFlow()

    override fun getUrlsForIngredientFlow(ingredientId: Long): Flow<List<IngredientStoreUrlEntity>> {
        return ingredientStoreUrlDao?.getUrlsForIngredientFlow(ingredientId) ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override suspend fun addIngredientStoreUrl(urlEntity: IngredientStoreUrlEntity): Long {
        return ingredientStoreUrlDao?.insert(urlEntity) ?: 0L
    }

    override suspend fun deleteIngredientStoreUrl(id: Long) {
        ingredientStoreUrlDao?.delete(id)
    }

    override fun getAllStoreUrls(): Flow<List<IngredientStoreUrlEntity>> {
        return ingredientStoreUrlDao?.getAllUrlsFlow() ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }

    override suspend fun getStoreUrls(): List<IngredientStoreUrlEntity> {
        return ingredientStoreUrlDao?.getAllUrls() ?: emptyList()
    }

    override suspend fun saveIngredientStoreUrl(urlEntity: IngredientStoreUrlEntity): Long {
        return ingredientStoreUrlDao?.insert(urlEntity) ?: 0L
    }
}
