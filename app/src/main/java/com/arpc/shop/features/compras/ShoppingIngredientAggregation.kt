package com.arpc.shop.features.compras

import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.units.Units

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
    val originalQuantity: String = "",
    val originalUnit: String = ""
)

/**
 * Resuelve la unidad fija en la que se debe agregar una cantidad.
 *
 * - Unidades estándar (mg, g, kg, l, ml, unidad, docena) se agrupan siempre en la unidad
 *   base de su familia: g para masa, ml para volumen y unidad para lo contable.
 * - Si el ingrediente tiene una conversión específica desde la unidad usada en la receta
 *   (por ejemplo 1 unidad de cebolla = 150 g), se agrupa en la unidad destino de esa conversión.
 * - Unidades no estándar (taza, cucharada, pizca...) solo se pueden sumar si existe una
 *   conversión explícita; en cualquier otro caso devuelve null y se reporta como conflicto.
 */
internal fun resolveTargetUnit(
    recipeUnit: String,
    canonicalUnit: String?,
    conversions: List<UnitConversionEntity>,
    ingredientId: Long?
): String? {
    val unit = Units.normalize(recipeUnit)
    if (unit.isEmpty()) return null

    if (ingredientId != null) {
        val specific = conversions.firstOrNull { conversion ->
            conversion.ingredientId == ingredientId &&
                Units.normalize(conversion.fromUnit) == unit &&
                Units.normalize(conversion.toUnit) != unit
        }
        if (specific != null) {
            return Units.baseUnitFor(specific.toUnit) ?: Units.normalize(specific.toUnit)
        }
    }

    val familyBase = Units.baseUnitFor(unit)
    if (familyBase != null) return familyBase

    val canonical = Units.normalize(canonicalUnit)
    if (canonical.isNotEmpty()) {
        val convertible = conversions.any { conversion ->
            Units.normalize(conversion.fromUnit) == unit &&
                Units.normalize(conversion.toUnit) == canonical &&
                (conversion.ingredientId == null || conversion.ingredientId == ingredientId)
        }
        if (convertible) return Units.baseUnitFor(canonical) ?: canonical
    }

    return null
}

/**
 * Sums numeric quantities for the same ingredient, converting every amount to a fixed
 * unit (g, ml or unidad) before adding. Rows that cannot be converted are returned
 * separately as conflicts and are never summed silently.
 */
internal fun aggregateShoppingIngredients(
    amounts: Iterable<ShoppingIngredientAmount>,
    conversions: List<UnitConversionEntity> = emptyList()
): List<AggregatedShoppingIngredient> {
    data class GroupKey(val ingredientId: Long?, val normalizedName: String?, val unit: String)

    val totals = linkedMapOf<GroupKey, Double>()
    val groupNames = linkedMapOf<GroupKey, String>()
    val conflicts = mutableListOf<AggregatedShoppingIngredient>()

    amounts.forEach { item ->
        val name = item.name.trim()
        val unit = item.unit.trim()
        val rawQty = item.quantity.trim().replace(',', '.').toDoubleOrNull()

        if (name.isEmpty() || unit.isEmpty() || rawQty == null || !rawQty.isFinite()) {
            return@forEach
        }

        val targetUnit = resolveTargetUnit(unit, item.canonicalUnit, conversions, item.ingredientId)
        val converted = if (targetUnit == null) {
            null
        } else {
            Units.convert(
                quantity = rawQty,
                fromUnit = unit,
                toUnit = targetUnit,
                conversions = conversions,
                ingredientId = item.ingredientId
            )
        }

        if (targetUnit == null || converted == null) {
            conflicts.add(
                AggregatedShoppingIngredient(
                    name = name,
                    quantity = rawQty,
                    unit = unit,
                    ingredientId = item.ingredientId,
                    isConflict = true,
                    originalQuantity = item.quantity,
                    originalUnit = unit
                )
            )
            return@forEach
        }

        val key = if (item.ingredientId != null) {
            GroupKey(item.ingredientId, null, targetUnit)
        } else {
            GroupKey(null, name.lowercase(), targetUnit)
        }
        groupNames.putIfAbsent(key, name)
        totals[key] = (totals[key] ?: 0.0) + converted
    }

    val aggregatedList = totals.map { (key, totalQty) ->
        AggregatedShoppingIngredient(
            name = groupNames.getValue(key),
            quantity = totalQty,
            unit = key.unit,
            ingredientId = key.ingredientId,
            isConflict = false
        )
    }

    return aggregatedList + conflicts
}
