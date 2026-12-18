package com.arpc.shop.core.database

import androidx.room.Embedded
import androidx.room.Relation

data class MenuMealWithPreparation(
    @Embedded val meal: MenuMeal,
    @Relation(
        parentColumn = "id",
        entityColumn = "menuMealId"
    )
    val preparation: Preparation? = null,
    @Relation(
        parentColumn = "recipeId",
        entityColumn = "id"
    )
    val recipe: Recipe? = null
)
