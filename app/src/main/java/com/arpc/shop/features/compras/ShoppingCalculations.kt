package com.arpc.shop.features.compras

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.database.convertToCanonical
import kotlin.math.max

internal fun computeToBuy(needed: Double, current: Double, min: Double): Double {
    val floorNeeded = max(needed, min)
    val remaining = floorNeeded - current
    return max(0.0, remaining)
}

internal fun computeUnitPrice(
    price: Double,
    packageQuantity: Double,
    packageUnit: String,
    canonicalUnit: String,
    conversions: List<UnitConversionEntity>,
    ingredientId: Long?
): Double? {
    if (price < 0.0 || packageQuantity <= 0.0) return null
    val convertedQty = convertToCanonical(
        quantity = packageQuantity,
        fromUnit = packageUnit,
        canonicalUnit = canonicalUnit,
        conversions = conversions,
        ingredientId = ingredientId
    ) ?: return null

    if (convertedQty <= 0.0) return null
    return price / convertedQty
}

internal fun cheapestOption(options: List<IngredientStoreUrlEntity>): IngredientStoreUrlEntity? {
    val validOptions = options.filter { it.lastUnitPrice != null && it.lastUnitPrice > 0.0 && it.lastUnitPrice.isFinite() }
    if (validOptions.isEmpty()) return null

    return validOptions.minWithOrNull(
        Comparator { a, b ->
            val priceCompare = a.lastUnitPrice!!.compareTo(b.lastUnitPrice!!)
            if (priceCompare != 0) {
                priceCompare
            } else {
                (b.lastCheckedAt ?: 0L).compareTo(a.lastCheckedAt ?: 0L)
            }
        }
    )
}
