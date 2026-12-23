package com.arpc.shop.features.compras

import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.database.convertToCanonical

/** One ingredient amount requested by a planned meal. */
internal data class ShoppingIngredientAmount(
    val name: String,
    val quantity: String,
    val unit: String,
    val ingredientId: Long? = null,
    val canonicalUnit: String? = null
)

internal data class AggregatedShoppingIngredient(
    val name: String,
    val quantity: Double,
    val unit: String,
    val ingredientId: Long? = null,
    val isConflict: Boolean = false,
    val originalQuantity: String = ""
)

/** Sums numeric quantities for the same ingredient and unit, ignoring invalid or incomplete rows. */
internal fun aggregateShoppingIngredients(
    amounts: Iterable<ShoppingIngredientAmount>,
    conversions: List<UnitConversionEntity> = emptyList()
): List<AggregatedShoppingIngredient> {
    data class GroupKey(val ingredientId: Long?, val normalizedName: String?, val canonicalUnit: String)

    val validGroups = linkedMapOf<GroupKey, Double>()
    val groupNames = linkedMapOf<GroupKey, Pair<String, String>>()
    val conflicts = mutableListOf<AggregatedShoppingIngredient>()

    amounts.forEach { item ->
        val name = item.name.trim()
        val unit = item.unit.trim()
        val rawQty = item.quantity.trim().replace(',', '.').toDoubleOrNull()

        if (name.isEmpty() || unit.isEmpty() || rawQty == null || !rawQty.isFinite()) {
            return@forEach
        }

        val targetUnit = item.canonicalUnit?.trim()?.ifEmpty { null }

        if (targetUnit == null) {
            conflicts.add(
                AggregatedShoppingIngredient(
                    name = name,
                    quantity = rawQty,
                    unit = unit,
                    ingredientId = item.ingredientId,
                    isConflict = true,
                    originalQuantity = item.quantity
                )
            )
            return@forEach
        }

        val converted = convertToCanonical(
            quantity = rawQty,
            fromUnit = unit,
            canonicalUnit = targetUnit,
            conversions = conversions,
            ingredientId = item.ingredientId
        )

        if (converted != null) {
            val key = if (item.ingredientId != null) {
                GroupKey(item.ingredientId, null, targetUnit.lowercase())
            } else {
                GroupKey(null, name.lowercase(), targetUnit.lowercase())
            }
            groupNames.putIfAbsent(key, name to targetUnit)
            validGroups[key] = (validGroups[key] ?: 0.0) + converted
        } else {
            conflicts.add(
                AggregatedShoppingIngredient(
                    name = name,
                    quantity = rawQty,
                    unit = unit,
                    ingredientId = item.ingredientId,
                    isConflict = true,
                    originalQuantity = item.quantity
                )
            )
        }
    }

    val aggregatedList = validGroups.map { (key, totalQty) ->
        val (name, targetUnit) = groupNames.getValue(key)
        AggregatedShoppingIngredient(
            name = name,
            quantity = totalQty,
            unit = targetUnit,
            ingredientId = key.ingredientId,
            isConflict = false
        )
    }

    return aggregatedList + conflicts
}
