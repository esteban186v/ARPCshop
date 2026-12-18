package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientCategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: IngredientCategory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<IngredientCategory>)

    @Query("SELECT * FROM ingredient_categories ORDER BY name ASC")
    fun getAll(): Flow<List<IngredientCategory>>

    @Query("SELECT * FROM ingredient_categories WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): IngredientCategory?
}
