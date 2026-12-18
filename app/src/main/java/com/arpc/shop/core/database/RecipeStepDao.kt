package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RecipeStepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<RecipeStep>)

    @Query("SELECT * FROM recipe_steps WHERE recipeId = :recipeId ORDER BY orderIndex ASC")
    suspend fun getByRecipeId(recipeId: Long): List<RecipeStep>

    @Query("DELETE FROM recipe_steps WHERE recipeId = :recipeId")
    suspend fun deleteByRecipeId(recipeId: Long)
}
