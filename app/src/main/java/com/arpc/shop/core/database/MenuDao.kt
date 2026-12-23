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
interface MenuDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(menu: Menu): Long

    @Update
    suspend fun update(menu: Menu)

    @Delete
    suspend fun delete(menu: Menu)

    @Query("DELETE FROM menus WHERE id = :menuId")
    suspend fun deleteById(menuId: Long)

    @Query("SELECT * FROM menus WHERE id = :id")
    suspend fun getById(id: Long): Menu?

    @Query("SELECT * FROM menus WHERE isTemplate = 0 ORDER BY startDate DESC")
    fun getAll(): Flow<List<Menu>>

    @Query("SELECT * FROM menus WHERE isTemplate = 1 ORDER BY name ASC")
    fun getAllTemplates(): Flow<List<Menu>>

    @Query("SELECT * FROM menus WHERE isTemplate = 0 AND startDate <= :date AND endDate >= :date")
    fun getActiveMenusForDate(date: Long): Flow<List<Menu>>

    @Transaction
    @Query("SELECT * FROM menus WHERE isTemplate = 0 AND startDate <= :endDate AND endDate >= :startDate")
    suspend fun getMenusWithDaysInRange(startDate: Long, endDate: Long): List<MenuWithDays>

    @Transaction
    @Query("SELECT * FROM menus WHERE id = :menuId")
    fun getMenuWithDays(menuId: Long): Flow<MenuWithDays?>
}
