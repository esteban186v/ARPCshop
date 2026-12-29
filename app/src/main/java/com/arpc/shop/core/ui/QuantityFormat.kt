package com.arpc.shop.core.ui

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/** Espacio irrompible: garantiza que la unidad nunca se separe del número. */
const val UNIT_GAP: String = "\u00A0"

private val ES: Locale = Locale.forLanguageTag("es-ES")
private val UNIT_FAMILY = setOf("ud", "unidad", "unidades", "docena", "pack")
private const val DASH = "—"

private fun df(min: Int, max: Int): DecimalFormat = DecimalFormat().apply {
    decimalFormatSymbols = DecimalFormatSymbols(ES)
    minimumFractionDigits = min
    maximumFractionDigits = max
    roundingMode = RoundingMode.HALF_UP
}

private fun normalizeUnit(unit: String?): String = unit?.trim().orEmpty()

fun scaleUnit(value: Double, unit: String): Pair<Double, String> {
    val lower = unit.trim().lowercase()
    return when {
        lower == "g" && abs(value) >= 1000.0 -> Pair(value / 1000.0, "kg")
        lower == "ml" && abs(value) >= 1000.0 -> Pair(value / 1000.0, "l")
        else -> Pair(value, unit.trim())
    }
}

/**
 * Cantidad + unidad en UNA sola cadena. Escala g→kg y ml→l desde 1000.
 * Unidad ausente → "(sin unidad)". Dato ausente → "—".
 */
fun fmtQty(value: Double?, unit: String?): String {
    if (value == null || !value.isFinite()) return DASH
    val u = normalizeUnit(unit)
    val isCount = u.lowercase() in UNIT_FAMILY
    val (scaled, label) = scaleUnit(value, u)
    val number = (if (isCount) df(0, 1) else df(0, 2)).format(scaled)
    val displayUnit = if (label.isEmpty()) "(sin unidad)" else label
    return number + UNIT_GAP + displayUnit
}

/** Ruta heredada: ShoppingItemEntity.quantity es String ("500" o "1,5"). */
fun fmtQtyText(quantity: String?, unit: String?): String {
    val raw = quantity?.trim()?.replace(",", ".")?.toDoubleOrNull()
    return fmtQty(raw, unit)
}

/** Precio por unidad canónica: 0,0020 €/g */
fun fmtUnitPrice(value: Double?, canonicalUnit: String?): String {
    if (value == null || !value.isFinite() || value <= 0.0) return DASH
    val u = normalizeUnit(canonicalUnit)
    val n = df(4, 4).format(value)
    return if (u.isEmpty()) n + UNIT_GAP + "€ (sin unidad de referencia)"
    else n + UNIT_GAP + "€/" + u
}

/** Dinero: 1,49 € */
fun fmtMoney(value: Double?, currency: String = "EUR"): String {
    if (value == null || !value.isFinite()) return DASH
    val symbol = if (currency.equals("EUR", ignoreCase = true)) "€" else currency.uppercase()
    return df(2, 2).format(value) + UNIT_GAP + symbol
}

/** Tamaño de paquete: idéntico a fmtQty, nombre explícito para la UI. */
fun fmtPack(qty: Double?, unit: String?): String = fmtQty(qty, unit)

/** Alias por compatibilidad */
fun formatQuantity(value: Double?, unit: String?): String = fmtQty(value, unit)
fun formatLegacyQuantity(quantity: String?, unit: String?): String = fmtQtyText(quantity, unit)
fun formatUnitPrice(value: Double?, canonicalUnit: String?): String = fmtUnitPrice(value, canonicalUnit)
fun formatMoney(value: Double?): String = fmtMoney(value)
fun formatPackage(qty: Double?, unit: String?): String = fmtPack(qty, unit)
