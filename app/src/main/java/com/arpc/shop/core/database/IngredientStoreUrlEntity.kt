package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingredient_store_urls",
    foreignKeys = [
        ForeignKey(
            entity = Ingredient::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = StoreEntity::class,
            parentColumns = ["id"],
            childColumns = ["storeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("ingredientId"),
        Index("storeId"),
        Index(value = ["ingredientId", "storeId", "url"], unique = true)
    ]
)
data class IngredientStoreUrlEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ingredientId: Long,
    val storeId: String,
    val url: String,
    val packageQuantity: Double,
    val packageUnit: String,
    val label: String = "",
    val lastPrice: Double? = null,
    val lastUnitPrice: Double? = null,
    val currency: String = "EUR",
    val lastCheckedAt: Long? = null,
    val lastStatus: String = "PENDING",
    val lastError: String = ""
)
