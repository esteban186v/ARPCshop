package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "menu_meals",
    foreignKeys = [
        ForeignKey(
            entity = MenuDay::class,
            parentColumns = ["id"],
            childColumns = ["menuDayId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Recipe::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("menuDayId"), Index("recipeId")]
)
data class MenuMeal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val menuDayId: Long,
    val mealType: String, // desayuno, merienda, postre, bebida, almuerzo, cena
    val recipeId: Long? = null
)
