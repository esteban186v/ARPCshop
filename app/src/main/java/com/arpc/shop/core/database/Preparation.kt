package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "preparations",
    foreignKeys = [
        ForeignKey(
            entity = MenuMeal::class,
            parentColumns = ["id"],
            childColumns = ["menuMealId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("menuMealId")]
)
data class Preparation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val menuMealId: Long,
    val preparedAt: Long = System.currentTimeMillis(),
    val confirmed: Boolean = true
)
