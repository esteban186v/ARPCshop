package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {
    // Shopping Items
    @Query("SELECT * FROM shopping_items")
    fun getAllShoppingItems(): Flow<List<ShoppingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllShoppingItems(items: List<ShoppingItemEntity>)

    @Query("UPDATE shopping_items SET isPurchased = :isPurchased WHERE id = :id")
    suspend fun updatePurchased(id: String, isPurchased: Boolean)

    @Query("DELETE FROM shopping_items")
    suspend fun clearShoppingItems()

    @Transaction
    suspend fun replaceGeneratedShoppingItems(items: List<ShoppingItemEntity>) {
        deleteGeneratedShoppingItems()
        if (items.isNotEmpty()) insertAllShoppingItems(items)
    }

    @Query("DELETE FROM shopping_items WHERE id LIKE 'generated:%'")
    suspend fun deleteGeneratedShoppingItems()

    // Stock Items
    @Query("SELECT * FROM stock_items")
    fun getAllStockItems(): Flow<List<StockItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItem(item: StockItemEntity)

    @Query("UPDATE stock_items SET currentStock = :newStock WHERE id = :id")
    suspend fun updateStockQuantity(id: String, newStock: Double)

    @Query("UPDATE stock_items SET minThreshold = :minThreshold WHERE id = :id")
    suspend fun updateStockMinThreshold(id: String, minThreshold: Double)

    // Stock Adjustments
    @Query("SELECT * FROM stock_adjustments WHERE stockItemId = :stockItemId ORDER BY dateTimestamp ASC")
    suspend fun getAdjustmentsForStock(stockItemId: String): List<StockAdjustmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdjustment(adjustment: StockAdjustmentEntity)

    @Query("DELETE FROM stock_adjustments WHERE id = :id")
    suspend fun deleteAdjustment(id: String)

    // Stores & Prices
    @Query("SELECT * FROM stores")
    fun getAllStores(): Flow<List<StoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: StoreEntity)

    @Query("SELECT * FROM price_observations ORDER BY observedAt DESC")
    fun getAllPriceObservations(): Flow<List<PriceObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceObservation(price: PriceObservationEntity)
}
