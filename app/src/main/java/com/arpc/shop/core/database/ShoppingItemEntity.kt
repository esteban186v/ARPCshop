package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey
    val id: String,
    val ingredientName: String,
    val quantity: String,
    val unit: String,
    val isPurchased: Boolean = false,
    val periodName: String = "Programado para el mes siguiente"
)
