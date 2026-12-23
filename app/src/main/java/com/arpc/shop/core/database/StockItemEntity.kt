package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_items",
    foreignKeys = [
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("ingredientId")]
)
data class StockItemEntity(
    @PrimaryKey
    val id: String,
    val ingredientName: String,
    val currentStock: Double,
    val unit: String,
    val minThreshold: Double = 1.0,
    val ingredientId: Long? = null
)
