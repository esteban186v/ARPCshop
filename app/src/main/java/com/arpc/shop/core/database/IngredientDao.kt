package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ingredient: Ingredient): Long

    @Query("SELECT * FROM ingredients ORDER BY name ASC")
    fun getAll(): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): Ingredient?

    @Query("SELECT * FROM ingredients WHERE id = :id")
    suspend fun getById(id: Long): Ingredient?

    @Query("UPDATE ingredients SET canonicalUnit = :canonicalUnit, unitFamily = :unitFamily WHERE id = :id")
    suspend fun updateUnitInfo(id: Long, canonicalUnit: String, unitFamily: String)
}
