package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey
    val id: String,
    val ingredientName: String,
    val currentStock: Double,
    val unit: String,
    val minThreshold: Double = 1.0
)
