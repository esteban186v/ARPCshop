package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "unit_conversions",
    foreignKeys = [
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ingredientId")]
)
data class UnitConversionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fromUnit: String,
    val toUnit: String,
    val factor: Double,
    val ingredientId: Long? = null // null = universal
)
