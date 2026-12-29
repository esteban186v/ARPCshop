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
    /**
     * Stock mínimo deseado. 0.0 significa "sin mínimo configurado": en ese caso la app
     * nunca marca el ingrediente como stock bajo ni compra de más por un umbral implícito.
     */
    val minThreshold: Double = 0.0,
    val ingredientId: Long? = null
)
