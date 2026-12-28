# Contrato C-GEM-0034 — Unidades siempre pegadas a la cantidad

| Campo | Valor |
|---|---|
| Spec | SPEC-006-compras-stock-precios |
| Tipo | Corrección de presentación. NO cambia cálculos ni datos. |
| Agente | Gemini (Android Studio) |
| Rama | feat/spec-006-unidades |
| Estado | EMITIDO |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el pulido mergeado (deprecaciones, comportamiento, migraciones).
Si no: DETENERSE.
git checkout -b feat/spec-006-unidades

## 1. Defecto reportado por el usuario
En Compras, "Ingredientes requeridos" muestra la cantidad necesaria SIN la unidad
al lado: no se sabe si 3 son gramos, kilos o unidades. Ocurre igual con el resto
de valores (stock, mínimo, a comprar, tamaño de paquete, precio por unidad).

Causa raíz: el número y la unidad se renderizan por separado, o la unidad se omite.
Corrección: una única función de formato que devuelve UNA cadena con el número y
la unidad unidas por espacio irrompible (U+00A0), usada en todas las pantallas.

## 2. Inventario previo OBLIGATORIO
Antes de cambiar nada, pegar la salida de:
Select-String -Path app\src\main\java\com\arpc\shop\features\compras\ShoppingListScreen.kt -Pattern "Requerido|Necesario|Stock|Mínimo|Minimo|Comprar|toBuyQuantity|quantityValue|stockAtGeneration|minAtGeneration|\.quantity|\.unit"
Select-String -Path app\src\main\java\com\arpc\shop\features\compras\InventoryScreen.kt -Pattern "currentStock|minThreshold|\.unit"
Select-String -Path app\src\main\java\com\arpc\shop\features\compras\IngredientUrlsDialog.kt -Pattern "packageQuantity|packageUnit|lastUnitPrice|lastPrice"
Reportar cuántos puntos muestran hoy un número sin unidad.

## 3. Alcance
### 3.1 Permitido
- core/ui/QuantityFormat.kt                                   (NUEVO)
- features/compras/ShoppingListScreen.kt
- features/compras/InventoryScreen.kt
- features/compras/IngredientUrlsDialog.kt
- app/src/test/java/com/arpc/shop/core/ui/QuantityFormatTest.kt (NUEVO)

### 3.2 Prohibido
- ShoppingViewModel.kt, ShoppingCalculations.kt, ShoppingIngredientAggregation.kt
- Entidades, DAOs, AppDatabase, esquemas JSON, repositorios
- features/recetario/**, features/planificador/**, features/home/**
- Gradle y dependencias
- Cambiar cualquier cálculo, validación o texto de negocio
- agents/STATUS.md, review.md. Mergear a main.

## 4. Implementación

### A. core/ui/QuantityFormat.kt — archivo NUEVO, completo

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

### B. ShoppingListScreen.kt — resumen de cantidades

Añadir este composable reutilizable en el archivo (o en QuantityFormat.kt si se
prefiere mantener la UI de compras junta). Usar FlowRow de
androidx.compose.foundation.layout, que YA está disponible: sin dependencias nuevas.

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    internal fun ShoppingQuantitySummary(
        required: Double?,
        stock: Double?,
        minimum: Double?,
        toBuy: Double?,
        unit: String?,
        modifier: Modifier = Modifier
    ) {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            QuantityPill("Requerido", formatQuantity(required, unit), emphasized = false)
            QuantityPill("En stock", formatQuantity(stock, unit), emphasized = false)
            QuantityPill("Mínimo", formatQuantity(minimum, unit), emphasized = false)
            QuantityPill("Comprar", formatQuantity(toBuy, unit), emphasized = true)
        }
    }

    @Composable
    private fun QuantityPill(label: String, valueWithUnit: String, emphasized: Boolean) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (emphasized) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer
                           else MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = valueWithUnit,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold
                )
            }
        }
    }

Sustituir en cada fila de ingrediente los Text sueltos de número por:

    ShoppingQuantitySummary(
        required = item.quantityValue,
        stock = item.stockAtGeneration,
        minimum = item.minAtGeneration,
        toBuy = item.toBuyQuantity,
        unit = item.unit
    )

Si quantityValue es 0 pero el campo heredado quantity tiene texto, usar
formatLegacyQuantity(item.quantity, item.unit) para el valor "Requerido".

Sección de conflictos: mostrar SIEMPRE la cantidad original con su unidad real,
no la canónica:

    Text(formatLegacyQuantity(item.quantity, item.unit))

Y el motivo: "No se pudo convertir «cucharadas» a la unidad del ingrediente".

### C. InventoryScreen.kt
Junto a cada campo de stock y de mínimo, mostrar la unidad del ingrediente usando
formatQuantity. El sufijo del campo debe ser la unidad real (g, ml, ud), nunca vacío.
El botón de prellenado debe anunciar la cantidad con unidad:
"Usar necesidad del mes: " + formatQuantity(needed, unit)

### D. IngredientUrlsDialog.kt
Por cada fila de precio:
- tamaño de paquete  → formatPackage(p.packageQuantity, p.packageUnit)
- precio             → formatMoney(p.lastPrice)
- precio por unidad  → formatUnitPrice(p.lastUnitPrice, canonicalUnit)
- si lastUnitPrice es null → "No comparable: revisa el tamaño del paquete"
  La etiqueta de la opción óptima debe incluir el precio por unidad con su unidad.

## 5. Tests — app/src/test/java/com/arpc/shop/core/ui/QuantityFormatTest.kt

    package com.arpc.shop.core.ui

    import org.junit.Assert.assertEquals
    import org.junit.Assert.assertTrue
    import org.junit.Test

    class QuantityFormatTest {

        @Test fun gramsBelowThousandKeepGrams() {
            assertEquals("500" + UNIT_GAP + "g", formatQuantity(500.0, "g"))
        }

        @Test fun gramsAtThousandScaleToKilograms() {
            assertEquals("1" + UNIT_GAP + "kg", formatQuantity(1000.0, "g"))
        }

        @Test fun gramsAboveThousandScaleWithCommaDecimal() {
            assertEquals("1,2" + UNIT_GAP + "kg", formatQuantity(1200.0, "g"))
        }

        @Test fun millilitresScaleToLitres() {
            assertEquals("1,5" + UNIT_GAP + "l", formatQuantity(1500.0, "ml"))
        }

        @Test fun millilitresBelowThousandStayMillilitres() {
            assertEquals("250" + UNIT_GAP + "ml", formatQuantity(250.0, "ml"))
        }

        @Test fun countsNeverScaleAndKeepUnit() {
            assertEquals("3" + UNIT_GAP + "ud", formatQuantity(3.0, "ud"))
            assertEquals("12" + UNIT_GAP + "ud", formatQuantity(12.0, "ud"))
        }

        @Test fun unknownUnitIsPreservedNotDropped() {
            assertEquals("2" + UNIT_GAP + "cucharadas", formatQuantity(2.0, "cucharadas"))
        }

        @Test fun zeroKeepsItsUnit() {
            assertEquals("0" + UNIT_GAP + "g", formatQuantity(0.0, "g"))
        }

        @Test fun nullAndNonFiniteRenderDashNeverBareNumber() {
            assertEquals("—", formatQuantity(null, "g"))
            assertEquals("—", formatQuantity(Double.NaN, "g"))
            assertEquals("—", formatQuantity(Double.POSITIVE_INFINITY, "g"))
            assertEquals("—", formatQuantity(-5.0, "g"))
        }

        @Test fun unitIsGluedWithNonBreakingSpace() {
            val out = formatQuantity(1200.0, "g")
            assertTrue(out.contains(UNIT_GAP))
            assertTrue(out.endsWith("kg"))
        }

        @Test fun legacyStringQuantityIsParsedWithComma() {
            assertEquals("1,5" + UNIT_GAP + "kg", formatLegacyQuantity("1500", "g"))
            assertEquals("1,5" + UNIT_GAP + "l", formatLegacyQuantity("1,5", "l"))
            assertEquals("—", formatLegacyQuantity("abc", "g"))
            assertEquals("—", formatLegacyQuantity(null, "g"))
        }

        @Test fun unitPriceCarriesCurrencyPerCanonicalUnit() {
            assertEquals("0,0020" + UNIT_GAP + "€/g", formatUnitPrice(0.002, "g"))
            assertEquals("—", formatUnitPrice(null, "g"))
            assertEquals("—", formatUnitPrice(0.0, "g"))
        }

        @Test fun moneyUsesSpanishFormat() {
            assertEquals("1,49" + UNIT_GAP + "€", formatMoney(1.49))
            assertEquals("—", formatMoney(null))
        }
    }

## 6. Criterios de aceptación (por CASO, no por conteo)
- [ ] AC-1: existe test que verifica 500 g → "500 g" con la unidad pegada
- [ ] AC-2: existe test que verifica 1200 g → "1,2 kg" (escalado y coma decimal)
- [ ] AC-3: existe test que verifica 1500 ml → "1,5 l"
- [ ] AC-4: existe test que verifica 3 ud → "3 ud" sin escalar
- [ ] AC-5: existe test que verifica que una unidad desconocida se conserva
- [ ] AC-6: existe test que verifica que null/NaN/infinito/negativo → "—", nunca número desnudo
- [ ] AC-7: existe test que verifica el espacio irrompible entre número y unidad
- [ ] AC-8: existe test que verifica el parseo de la cadena heredada con coma
- [ ] AC-9: existe test que verifica "0,0020 €/g"
- [ ] AC-10: en la lista, los cuatro valores (Requerido, En stock, Mínimo, Comprar) muestran unidad
- [ ] AC-11: la sección de conflictos muestra la cantidad con su unidad ORIGINAL
- [ ] AC-12: Inventario muestra unidad junto a stock y mínimo
- [ ] AC-13: el diálogo de URLs muestra paquete, precio y precio por unidad con unidades
- [ ] AC-14: ningún cálculo, validación ni entidad cambió
- [ ] AC-15: assembleDebug compila sin warnings propios
- [ ] AC-16: testDebugUnitTest pasa con 114 tests (101 previos + 13 nuevos)

## 7. Verificación obligatoria
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Pegar en el chat la salida COMPLETA del conteo por clase:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

Confirmar que no se tocó lógica fuera de alcance:
git diff main...HEAD --name-only

## 8. Entrega
En agents/gemini/executions/C-GEM-0034-unidades-visibles/
- report.md: inventario previo de puntos sin unidad, qué se cambió, decisiones,
  desviaciones, bloqueos. SIN hashes, SIN lista de archivos, SIN diff.patch.
- logs/assembleDebug.log y logs/testDebugUnitTest.log con Out-File -Encoding utf8
  PROHIBIDO `>` de PowerShell.
  Push de la rama al terminar.

## 9. Reglas
1. Corrección de presentación. Si un cálculo parece mal, REPORTARLO y detenerse.
2. Bloqueo → report.md y DETENERSE. No afirmar resultados no ejecutados.
3. Commits en feat/spec-006-unidades. NO tocar main.