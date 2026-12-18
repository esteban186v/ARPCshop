package com.arpc.shop.core.database

import androidx.room.Embedded
import androidx.room.Relation

data class RecipeIngredientWithDetails(
    @Embedded val recipeIngredient: RecipeIngredient,
    @Relation(
        parentColumn = "ingredientId",
        entityColumn = "id"
    )
    val ingredient: Ingredient
)
