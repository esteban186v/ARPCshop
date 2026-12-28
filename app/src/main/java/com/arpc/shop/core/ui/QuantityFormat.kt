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

/**
 * Cantidad + unidad en UNA sola cadena. Escala g→kg y ml→l desde 1000.
 * Nunca devuelve un número desnudo cuando se conoce la unidad.
 */
fun formatQuantity(value: Double?, unit: String?): String {
    val u = normalizeUnit(unit)
    if (value == null || !value.isFinite() || value < 0.0) return DASH
    val lower = u.lowercase()
    val isCount = lower in UNIT_FAMILY
    val scaled: Double
    val label: String
    when {
        lower == "g" && abs(value) >= 1000.0 -> { scaled = value / 1000.0; label = "kg" }
        lower == "ml" && abs(value) >= 1000.0 -> { scaled = value / 1000.0; label = "l" }
        else -> { scaled = value; label = u }
    }
    val pattern = if (isCount) df(0, 1) else df(0, 2)
    val number = pattern.format(scaled)
    return if (label.isEmpty()) number else number + UNIT_GAP + label
}

/** Ruta heredada: ShoppingItemEntity.quantity es String ("500" o "1,5"). */
fun formatLegacyQuantity(quantity: String?, unit: String?): String {
    val raw = quantity?.trim()?.replace(",", ".")?.toDoubleOrNull()
    return formatQuantity(raw, unit)
}

/** Precio por unidad canónica: 0,0020 €/g */
fun formatUnitPrice(value: Double?, canonicalUnit: String?): String {
    val u = normalizeUnit(canonicalUnit)
    if (value == null || !value.isFinite() || value <= 0.0) return DASH
    val n = df(4, 5).format(value)
    return if (u.isEmpty()) n else n + UNIT_GAP + "€/" + u
}

/** Dinero: 1,49 € */
fun formatMoney(value: Double?): String {
    if (value == null || !value.isFinite()) return DASH
    return df(2, 2).format(value) + UNIT_GAP + "€"
}

/** Tamaño de paquete: idéntico a formatQuantity, nombre explícito para la UI. */
fun formatPackage(qty: Double?, unit: String?): String = formatQuantity(qty, unit)
