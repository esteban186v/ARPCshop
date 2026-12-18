package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredient_categories")
data class IngredientCategory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)
