package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuMealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(menuMeal: MenuMeal): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(menuMeals: List<MenuMeal>): List<Long>

    @Query("SELECT * FROM menu_meals WHERE menuDayId = :menuDayId")
    suspend fun getByMenuDayId(menuDayId: Long): List<MenuMeal>

    @Query("UPDATE menu_meals SET recipeId = :recipeId WHERE id = :menuMealId")
    suspend fun updateRecipe(menuMealId: Long, recipeId: Long?)

    @Query("DELETE FROM menu_meals WHERE menuDayId = :menuDayId")
    suspend fun deleteByMenuDayId(menuDayId: Long)

    @Transaction
    @Query("""
        SELECT mm.* FROM menu_meals mm
        INNER JOIN menu_days md ON mm.menuDayId = md.id
        INNER JOIN menus m ON md.menuId = m.id
        WHERE m.isTemplate = 0 AND md.date = :today
    """)
    fun getPreparationsForDay(today: Long): Flow<List<MenuMealWithPreparation>>
}
