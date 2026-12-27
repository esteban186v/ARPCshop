package com.arpc.shop.features.compras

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
