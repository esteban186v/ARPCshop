package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shopping_items",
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
data class ShoppingItemEntity(
    @PrimaryKey
    val id: String,
    val ingredientName: String,
    val quantity: String,
    val unit: String,
    val isPurchased: Boolean = false,
    val periodName: String = "Programado para el mes siguiente",
    val ingredientId: Long? = null,
    val quantityValue: Double = 0.0,
    val stockAtGeneration: Double = 0.0,
    val minAtGeneration: Double = 0.0,
    val toBuyQuantity: Double = 0.0
)
