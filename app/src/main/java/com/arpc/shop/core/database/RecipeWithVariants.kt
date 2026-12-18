package com.arpc.shop.core.database

import androidx.room.Embedded
import androidx.room.Relation

data class RecipeWithVariants(
    @Embedded val recipe: Recipe,
    @Relation(
        parentColumn = "id",
        entityColumn = "originalRecipeId"
    )
    val variants: List<Recipe>
)
