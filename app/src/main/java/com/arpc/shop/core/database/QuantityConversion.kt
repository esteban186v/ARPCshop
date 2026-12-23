package com.arpc.shop.core.database

internal fun convertToCanonical(
    quantity: Double,
    fromUnit: String,
    canonicalUnit: String,
    conversions: List<UnitConversionEntity>,
    ingredientId: Long?
): Double? {
    val fromTrim = fromUnit.trim()
    val canonicalTrim = canonicalUnit.trim()

    if (fromTrim.equals(canonicalTrim, ignoreCase = true)) {
        return quantity
    }

    val matchingConversion = if (ingredientId != null) {
        conversions.firstOrNull { conv ->
            conv.ingredientId == ingredientId &&
                conv.fromUnit.trim().equals(fromTrim, ignoreCase = true) &&
                conv.toUnit.trim().equals(canonicalTrim, ignoreCase = true)
        } ?: conversions.firstOrNull { conv ->
            conv.ingredientId == null &&
                conv.fromUnit.trim().equals(fromTrim, ignoreCase = true) &&
                conv.toUnit.trim().equals(canonicalTrim, ignoreCase = true)
        }
    } else {
        conversions.firstOrNull { conv ->
            conv.ingredientId == null &&
                conv.fromUnit.trim().equals(fromTrim, ignoreCase = true) &&
                conv.toUnit.trim().equals(canonicalTrim, ignoreCase = true)
        }
    }

    return if (matchingConversion != null) {
        quantity * matchingConversion.factor
    } else {
        null
    }
}
