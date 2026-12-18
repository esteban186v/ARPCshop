package com.arpc.shop.core.database

import androidx.room.Embedded
import androidx.room.Relation

data class MenuMealWithRecipe(
    @Embedded val meal: MenuMeal,
    @Relation(
        parentColumn = "recipeId",
        entityColumn = "id"
    )
    val recipe: Recipe? = null
)
