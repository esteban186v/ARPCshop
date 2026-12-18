package com.arpc.shop.core.database

import androidx.room.Embedded
import androidx.room.Relation

data class MenuDayWithMeals(
    @Embedded val day: MenuDay,
    @Relation(
        entity = MenuMeal::class,
        parentColumn = "id",
        entityColumn = "menuDayId"
    )
    val meals: List<MenuMealWithRecipe> = emptyList()
)
