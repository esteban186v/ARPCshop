package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MenuDayDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(menuDay: MenuDay): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(menuDays: List<MenuDay>): List<Long>

    @Query("SELECT * FROM menu_days WHERE menuId = :menuId ORDER BY date ASC, dayOfWeek ASC")
    suspend fun getByMenuId(menuId: Long): List<MenuDay>

    @Query("DELETE FROM menu_days WHERE menuId = :menuId")
    suspend fun deleteByMenuId(menuId: Long)
}
