package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientStoreUrlDao {
    @Query("SELECT * FROM ingredient_store_urls WHERE ingredientId = :ingredientId")
    fun getUrlsForIngredientFlow(ingredientId: Long): Flow<List<IngredientStoreUrlEntity>>

    @Query("SELECT * FROM ingredient_store_urls WHERE ingredientId = :ingredientId")
    suspend fun getUrlsForIngredient(ingredientId: Long): List<IngredientStoreUrlEntity>

    @Query("SELECT * FROM ingredient_store_urls")
    fun getAllUrlsFlow(): Flow<List<IngredientStoreUrlEntity>>

    @Query("SELECT * FROM ingredient_store_urls")
    suspend fun getAllUrls(): List<IngredientStoreUrlEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: IngredientStoreUrlEntity): Long

    @Query("DELETE FROM ingredient_store_urls WHERE id = :id")
    suspend fun delete(id: Long)
}
