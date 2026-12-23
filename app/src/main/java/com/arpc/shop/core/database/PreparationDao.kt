package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PreparationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preparation: Preparation): Long

    @Query("""SELECT p.* FROM preparations p
        JOIN menu_meals m ON p.menuMealId = m.id
        JOIN menu_days d ON m.menuDayId = d.id WHERE d.menuId = :menuId""")
    fun observeMenu(menuId: Long): kotlinx.coroutines.flow.Flow<List<Preparation>>

    @Update
    suspend fun update(preparation: Preparation)

    @Query("SELECT * FROM preparations WHERE menuMealId = :menuMealId LIMIT 1")
    suspend fun getByMenuMealId(menuMealId: Long): Preparation?

    @Query("DELETE FROM preparations WHERE menuMealId = :menuMealId")
    suspend fun deleteByMenuMealId(menuMealId: Long)
}
