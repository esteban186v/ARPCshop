package com.arpc.shop.core.database

import androidx.room.Embedded
import androidx.room.Relation

data class MenuWithDays(
    @Embedded val menu: Menu,
    @Relation(
        entity = MenuDay::class,
        parentColumn = "id",
        entityColumn = "menuId"
    )
    val days: List<MenuDayWithMeals> = emptyList()
)
