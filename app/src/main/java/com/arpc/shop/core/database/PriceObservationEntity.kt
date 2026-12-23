package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "price_observations")
data class PriceObservationEntity(
    @PrimaryKey
    val id: String,
    val ingredientName: String,
    val storeName: String,
    val productUrl: String,
    val price: Double,
    val currency: String,
    val observedAt: Long,
    val isManual: Boolean = true
)
