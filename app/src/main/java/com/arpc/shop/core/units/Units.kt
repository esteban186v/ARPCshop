package com.arpc.shop.core.units

import com.arpc.shop.core.database.UnitConversionEntity

/**
 * Familias de unidades que la aplicación sabe convertir sin configuración adicional.
 * Cada familia tiene una unidad base fija: g (masa), ml (volumen) y unidad (contable).
 */
enum class UnitFamily(val key: String, val baseUnit: String) {
    MASS("masa", "g"),
    VOLUME("volumen", "ml"),
    COUNT("contable", "unidad"),
    UNKNOWN("desconocida", "");

    companion object {
        fun fromKey(key: String?): UnitFamily = when (key?.trim()?.lowercase()) {
            "masa" -> MASS
            "volumen" -> VOLUME
            "contable" -> COUNT
            else -> UNKNOWN
        }
    }
}

data class UnitDefinition(
    val canonical: String,
    val family: UnitFamily,
    val factorToBase: Double
)

/**
 * Sistema de unidades de la aplicación.
 *
 * Regla de producto: todas las cantidades se expresan en medidas fijas
 * (mg, g, kg, l, ml) y "unidad" solo para ingredientes que se cuentan por unidades.
 * Las conversiones universales (masa ↔ masa, volumen ↔ volumen, unidad ↔ unidad)
 * están integradas en el código y no dependen de la tabla unit_conversions.
 * La tabla unit_conversions se usa para conversiones específicas por ingrediente
 * (por ejemplo 1 unidad de cebolla = 150 g), que tienen prioridad sobre las universales.
 */
object Units {

    private val definitions: Map<String, UnitDefinition> = buildMap {
        fun register(canonical: String, family: UnitFamily, factor: Double, vararg aliases: String) {
            val definition = UnitDefinition(canonical = canonical, family = family, factorToBase = factor)
            put(canonical, definition)
            aliases.forEach { alias -> put(alias, definition) }
        }

        register("mg", UnitFamily.MASS, 0.001, "miligramo", "miligramos")
        register("g", UnitFamily.MASS, 1.0, "gr", "grs", "gramo", "gramos")
        register("kg", UnitFamily.MASS, 1000.0, "kilo", "kilos", "kilogramo", "kilogramos")
        register("ml", UnitFamily.VOLUME, 1.0, "mililitro", "mililitros", "cc")
        register("l", UnitFamily.VOLUME, 1000.0, "lt", "lts", "litro", "litros")
        register("unidad", UnitFamily.COUNT, 1.0, "unidades", "ud", "uds", "u", "pz", "pieza", "piezas")
        register("docena", UnitFamily.COUNT, 12.0, "docenas")
    }

    /** Unidades que se muestran al usuario como opciones fijas. */
    val STANDARD_UNITS: List<String> = listOf("mg", "g", "kg", "ml", "l", "unidad")

    /** Devuelve la clave normalizada de una unidad (por ejemplo "Gramos" -> "g"). */
    fun normalize(unit: String?): String {
        val raw = unit?.trim()?.lowercase().orEmpty()
        if (raw.isEmpty()) return ""
        return definitions[raw]?.canonical ?: raw
    }

    fun definitionOf(unit: String?): UnitDefinition? {
        val key = normalize(unit)
        if (key.isEmpty()) return null
        return definitions[key]
    }

    fun isKnown(unit: String?): Boolean = definitionOf(unit) != null

    fun familyOf(unit: String?): UnitFamily = definitionOf(unit)?.family ?: UnitFamily.UNKNOWN

    /** Unidad base de la familia a la que pertenece la unidad indicada (g, ml o unidad). */
    fun baseUnitFor(unit: String?): String? = definitionOf(unit)?.family?.baseUnit?.takeIf { it.isNotEmpty() }

    /**
     * Unidad fija de referencia para un ingrediente a partir de su unidad canónica guardada.
     * "kg" -> "g", "l" -> "ml", "ud" -> "unidad". Si la unidad guardada no es estándar se respeta.
     */
    fun fixedBaseFor(canonicalUnit: String?): String {
        val base = baseUnitFor(canonicalUnit)
        if (base != null) return base
        return normalize(canonicalUnit).ifEmpty { "unidad" }
    }

    /**
     * Convierte [quantity] de [fromUnit] a [toUnit].
     *
     * Orden de resolución:
     * 1. Conversión específica del ingrediente (unit_conversions con ingredientId).
     * 2. Conversión integrada de la misma familia (mg/g/kg, ml/l, unidad/docena).
     * 3. Conversión universal de la tabla (ingredientId = null).
     * Devuelve null cuando no existe una ruta de conversión.
     */
    fun convert(
        quantity: Double,
        fromUnit: String?,
        toUnit: String?,
        conversions: List<UnitConversionEntity> = emptyList(),
        ingredientId: Long? = null
    ): Double? {
        if (!quantity.isFinite()) return null
        val from = normalize(fromUnit)
        val to = normalize(toUnit)
        if (from.isEmpty() || to.isEmpty()) return null
        if (from == to) return quantity

        if (ingredientId != null) {
            val specific = findFactor(conversions, from, to, ingredientId)
            if (specific != null) return quantity * specific
        }

        val fromDefinition = definitionOf(from)
        val toDefinition = definitionOf(to)
        if (fromDefinition != null && toDefinition != null && fromDefinition.family == toDefinition.family) {
            return quantity * fromDefinition.factorToBase / toDefinition.factorToBase
        }

        val universal = findFactor(conversions, from, to, null)
        if (universal != null) return quantity * universal

        return null
    }

    private fun findFactor(
        conversions: List<UnitConversionEntity>,
        from: String,
        to: String,
        ingredientId: Long?
    ): Double? {
        val direct = conversions.firstOrNull { conversion ->
            sameOwner(conversion.ingredientId, ingredientId) &&
                normalize(conversion.fromUnit) == from &&
                normalize(conversion.toUnit) == to
        }
        if (direct != null && direct.factor > 0.0) return direct.factor

        val reverse = conversions.firstOrNull { conversion ->
            sameOwner(conversion.ingredientId, ingredientId) &&
                normalize(conversion.fromUnit) == to &&
                normalize(conversion.toUnit) == from
        }
        if (reverse != null && reverse.factor > 0.0) return 1.0 / reverse.factor

        return null
    }

    private fun sameOwner(conversionIngredientId: Long?, requestedIngredientId: Long?): Boolean =
        if (requestedIngredientId == null) conversionIngredientId == null
        else conversionIngredientId == requestedIngredientId
}

/**
 * Convierte una cantidad a la unidad fija de su familia. Si la unidad no es estándar
 * devuelve la cantidad tal cual para no perder información.
 */
internal fun normaliseToFamilyBase(quantity: Double, unit: String?): Pair<Double, String> {
    val base = Units.baseUnitFor(unit)
    if (base == null) {
        val raw = Units.normalize(unit)
        return Pair(quantity, raw.ifEmpty { "unidad" })
    }
    val converted = Units.convert(quantity, unit, base) ?: quantity
    return Pair(converted, base)
}
