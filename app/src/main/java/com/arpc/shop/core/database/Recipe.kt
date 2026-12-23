package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recipes",
    foreignKeys = [
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["originalRecipeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("originalRecipeId")]
)
data class Recipe(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val difficulty: String,
    val prepTimeMinutes: Int,
    val originalRecipeId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun Recipe.categorySet(): Set<String> = category.split(',')
    .map { it.trim().lowercase() }
    .filter { it.isNotEmpty() }
    .toSet()

fun Recipe.displayCategories(): String = categorySet()
    .joinToString(", ") { it.replaceFirstChar(Char::uppercase) }
