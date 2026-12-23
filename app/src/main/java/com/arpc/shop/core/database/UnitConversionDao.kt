package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UnitConversionDao {
    @Query("SELECT * FROM unit_conversions")
    fun getAllConversionsFlow(): Flow<List<UnitConversionEntity>>

    @Query("SELECT * FROM unit_conversions")
    suspend fun getAllConversions(): List<UnitConversionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conversion: UnitConversionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(conversions: List<UnitConversionEntity>)
}
