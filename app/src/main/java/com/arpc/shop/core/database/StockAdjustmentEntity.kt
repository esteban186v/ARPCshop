package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_adjustments",
    foreignKeys = [
        ForeignKey(
            entity = StockItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["stockItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("stockItemId")]
)
data class StockAdjustmentEntity(
    @PrimaryKey
    val id: String,
    val stockItemId: String,
    val amount: Double,
    val origin: String,
    val dateTimestamp: Long
)
