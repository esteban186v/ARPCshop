package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: Recipe): Long

    @Update
    suspend fun update(recipe: Recipe)

    @Delete
    suspend fun delete(recipe: Recipe)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getById(id: Long): Recipe?

    @Query("SELECT * FROM recipes ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Recipe>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE originalRecipeId IS NULL ORDER BY createdAt DESC")
    fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getByIdFull(id: Long): RecipeFull?
}
