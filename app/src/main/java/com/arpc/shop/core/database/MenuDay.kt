package com.arpc.shop.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "menu_days",
    foreignKeys = [
        ForeignKey(
            entity = Menu::class,
            parentColumns = ["id"],
            childColumns = ["menuId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("menuId")]
)
data class MenuDay(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val menuId: Long,
    val date: Long = 0L,
    val dayOfWeek: Int // 1 = Lunes, 2 = Martes, ..., 7 = Domingo
)
