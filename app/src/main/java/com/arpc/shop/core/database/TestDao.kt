package com.arpc.shop.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TestEntity): Long

    @Query("SELECT * FROM test_entity ORDER BY id DESC")
    fun getAll(): Flow<List<TestEntity>>
}
