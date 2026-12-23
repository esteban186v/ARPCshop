package com.arpc.shop.features.compras

/** One ingredient amount requested by a planned meal. */
internal data class ShoppingIngredientAmount(
    val name: String,
    val quantity: String,
    val unit: String
)

internal data class AggregatedShoppingIngredient(
    val name: String,
    val quantity: Double,
    val unit: String
)

/** Sums numeric quantities for the same ingredient and unit, ignoring invalid or incomplete rows. */
internal fun aggregateShoppingIngredients(
    amounts: Iterable<ShoppingIngredientAmount>
): List<AggregatedShoppingIngredient> {
    data class Key(val normalizedName: String, val normalizedUnit: String)

    val names = linkedMapOf<Key, Pair<String, String>>()
    val totals = linkedMapOf<Key, Double>()
    amounts.forEach { item ->
        val name = item.name.trim()
        val unit = item.unit.trim()
        val quantity = item.quantity.trim().replace(',', '.').toDoubleOrNull()
        if (name.isEmpty() || unit.isEmpty() || quantity == null || !quantity.isFinite()) return@forEach
        val key = Key(name.lowercase(), unit.lowercase())
        names.putIfAbsent(key, name to unit)
        totals[key] = (totals[key] ?: 0.0) + quantity
    }
    return totals.map { (key, quantity) ->
        val (name, unit) = names.getValue(key)
        AggregatedShoppingIngredient(name, quantity, unit)
    }
}
