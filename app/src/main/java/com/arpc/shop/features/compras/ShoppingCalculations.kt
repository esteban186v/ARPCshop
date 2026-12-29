package com.arpc.shop.features.compras

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StockAdjustmentEntity
import com.arpc.shop.core.database.StockItemEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.units.Units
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
    val baseUnit = Units.fixedBaseFor(canonicalUnit)
    val convertedQty = Units.convert(
        quantity = packageQuantity,
        fromUnit = packageUnit,
        toUnit = baseUnit,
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

/** Convierte el stock registrado a la unidad fija en la que se calcula la lista. */
internal fun stockInUnit(
    stock: StockItemEntity?,
    targetUnit: String,
    conversions: List<UnitConversionEntity>,
    ingredientId: Long?
): Double {
    if (stock == null) return 0.0
    if (stock.currentStock <= 0.0) return 0.0
    val converted = Units.convert(
        quantity = stock.currentStock,
        fromUnit = stock.unit,
        toUnit = targetUnit,
        conversions = conversions,
        ingredientId = ingredientId ?: stock.ingredientId
    )
    return if (converted != null && converted.isFinite() && converted > 0.0) converted else 0.0
}

/** Un ingrediente de la lista de compras asignado a la tienda donde es más económico. */
data class StorePlanItem(
    val ingredientName: String,
    val toBuy: Double,
    val unit: String,
    val unitPrice: Double? = null,
    val estimatedCost: Double? = null
)

/** Lista de compras agrupada por tienda según el precio por unidad más barato. */
data class StorePlan(
    val storeId: String? = null,
    val storeName: String,
    val items: List<StorePlanItem> = emptyList(),
    val estimatedTotal: Double = 0.0,
    val hasPrices: Boolean = true
)

internal const val UNKNOWN_STORE_NAME = "Sin precio conocido"

/**
 * Agrupa los ingredientes pendientes de compra por la tienda que los tiene más baratos.
 * Solo entran los ítems sin conflicto de unidades y con cantidad a comprar > 0.
 * Los ítems sin ninguna URL con precio se agrupan aparte para no ocultarlos.
 */
internal fun buildStorePlan(
    items: List<ShoppingItemEntity>,
    urls: List<IngredientStoreUrlEntity>,
    stores: List<StoreEntity>
): List<StorePlan> {
    val pending = items.filter { item ->
        !item.id.contains("conflict") && item.toBuyQuantity > 0.0 && item.ingredientId != null
    }
    if (pending.isEmpty()) return emptyList()

    val storeNames = stores.associate { it.id to it.name }
    val priced = linkedMapOf<String, MutableList<StorePlanItem>>()
    val unpriced = mutableListOf<StorePlanItem>()

    pending.forEach { item ->
        val options = urls.filter { it.ingredientId != null && it.ingredientId == item.ingredientId }
        val best = cheapestOption(options)
        if (best == null) {
            unpriced.add(
                StorePlanItem(
                    ingredientName = item.ingredientName,
                    toBuy = item.toBuyQuantity,
                    unit = item.unit
                )
            )
        } else {
            val storeName = storeNames[best.storeId] ?: best.storeId
            val unitPrice = best.lastUnitPrice
            val cost = unitPrice?.let { it * item.toBuyQuantity }
            priced.getOrPut(storeName) { mutableListOf() }.add(
                StorePlanItem(
                    ingredientName = item.ingredientName,
                    toBuy = item.toBuyQuantity,
                    unit = item.unit,
                    unitPrice = unitPrice,
                    estimatedCost = cost
                )
            )
        }
    }

    val plans = priced.map { (storeName, storeItems) ->
        StorePlan(
            storeId = stores.firstOrNull { it.name == storeName }?.id,
            storeName = storeName,
            items = storeItems.sortedBy { it.ingredientName.lowercase() },
            estimatedTotal = storeItems.sumOf { it.estimatedCost ?: 0.0 },
            hasPrices = true
        )
    }.sortedBy { it.storeName.lowercase() }

    val result = plans.toMutableList()
    if (unpriced.isNotEmpty()) {
        result.add(
            StorePlan(
                storeId = null,
                storeName = UNKNOWN_STORE_NAME,
                items = unpriced.sortedBy { it.ingredientName.lowercase() },
                estimatedTotal = 0.0,
                hasPrices = false
            )
        )
    }
    return result
}

/** Cambio de stock que produce marcar (o desmarcar) un ítem como comprado. */
data class StockChange(
    val stock: StockItemEntity,
    val adjustment: StockAdjustmentEntity
)

/**
 * Calcula el nuevo stock al marcar un ítem como comprado. Si el ingrediente todavía no
 * tiene registro de stock se crea uno nuevo en la unidad fija del ítem.
 * Devuelve null si el ítem no requiere compra o si las unidades no son comparables.
 */
internal fun planPurchaseStock(
    stock: StockItemEntity?,
    item: ShoppingItemEntity,
    conversions: List<UnitConversionEntity>,
    now: Long
): StockChange? {
    if (item.toBuyQuantity <= 0.0 || item.id.contains("conflict")) return null

    if (stock == null) {
        val newStock = StockItemEntity(
            id = "stock_${item.ingredientId ?: item.ingredientName.lowercase().trim()}",
            ingredientName = item.ingredientName,
            currentStock = item.toBuyQuantity,
            unit = item.unit,
            minThreshold = item.minAtGeneration.coerceAtLeast(0.0),
            ingredientId = item.ingredientId
        )
        val adjustment = StockAdjustmentEntity(
            id = "adj_compra_$now",
            stockItemId = newStock.id,
            amount = item.toBuyQuantity,
            origin = "COMPRA",
            dateTimestamp = now
        )
        return StockChange(newStock, adjustment)
    }

    val delta = Units.convert(
        quantity = item.toBuyQuantity,
        fromUnit = item.unit,
        toUnit = stock.unit,
        conversions = conversions,
        ingredientId = item.ingredientId ?: stock.ingredientId
    ) ?: return null

    val updated = stock.copy(currentStock = (stock.currentStock + delta).coerceAtLeast(0.0))
    val adjustment = StockAdjustmentEntity(
        id = "adj_compra_$now",
        stockItemId = stock.id,
        amount = delta,
        origin = "COMPRA",
        dateTimestamp = now
    )
    return StockChange(updated, adjustment)
}

/**
 * Revierte el efecto de [planPurchaseStock] cuando el usuario desmarca un ítem comprado.
 */
internal fun planPurchaseRevert(
    stock: StockItemEntity?,
    item: ShoppingItemEntity,
    conversions: List<UnitConversionEntity>,
    now: Long
): StockChange? {
    if (stock == null || item.toBuyQuantity <= 0.0 || item.id.contains("conflict")) return null

    val delta = Units.convert(
        quantity = item.toBuyQuantity,
        fromUnit = item.unit,
        toUnit = stock.unit,
        conversions = conversions,
        ingredientId = item.ingredientId ?: stock.ingredientId
    ) ?: return null

    val updated = stock.copy(currentStock = (stock.currentStock - delta).coerceAtLeast(0.0))
    val adjustment = StockAdjustmentEntity(
        id = "adj_compra_anulada_$now",
        stockItemId = stock.id,
        amount = -delta,
        origin = "COMPRA ANULADA",
        dateTimestamp = now
    )
    return StockChange(updated, adjustment)
}
