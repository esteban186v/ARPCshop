package com.arpc.shop.core.database

import com.arpc.shop.core.units.Units

internal fun convertToCanonical(
    quantity: Double,
    fromUnit: String,
    canonicalUnit: String,
    conversions: List<UnitConversionEntity>,
    ingredientId: Long?
): Double? = Units.convert(
    quantity = quantity,
    fromUnit = fromUnit,
    toUnit = canonicalUnit,
    conversions = conversions,
    ingredientId = ingredientId
)
