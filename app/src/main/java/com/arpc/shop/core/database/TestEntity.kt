package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_entity")
data class TestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
