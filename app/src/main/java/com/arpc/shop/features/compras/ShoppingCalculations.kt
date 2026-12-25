package com.arpc.shop.features.compras

import kotlin.math.max

internal fun computeToBuy(needed: Double, current: Double, min: Double): Double {
    val floorNeeded = max(needed, min)
    val remaining = floorNeeded - current
    return max(0.0, remaining)
}
