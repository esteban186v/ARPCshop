# Ejecución C-GEM-0034-unidades-visibles — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0034-unidades-visibles |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-29 |
| Rama | feat/spec-006-unidades |

## 1. Inventario Pantalla → Antes → Después
Se realizó el barrido de todas las pantallas de Compras corrigiendo cada punto donde un valor numérico se mostraba sin la unidad pegada o sin espacio irrompible:

### A. `ShoppingListScreen.kt` (Lista de Compras)
- **Necesario**:
  - *Antes*: `"Necesario: ${item.quantityValue} ${item.unit}"` (Espacio regular, sin escalado `g`→`kg` ni coma `es-ES`).
  - *Después*: `QuantitySummaryRow` → `fmtQty(item.quantityValue, item.unit)` (ej: `"1,2\u00A0kg"`).
- **En Stock**:
  - *Antes*: `"En stock: ${item.stockAtGeneration} ${item.unit}"`.
  - *Después*: `QuantitySummaryRow` → `fmtQty(item.stockAtGeneration, item.unit)`.
- **Mínimo**:
  - *Antes*: `"Mínimo: ${item.minAtGeneration} ${item.unit}"`.
  - *Después*: `QuantitySummaryRow` → `fmtQty(item.minAtGeneration, item.unit)`.
- **Comprar**:
  - *Antes*: `"Comprar: ${item.toBuyQuantity} ${item.unit}"`.
  - *Después*: `QuantitySummaryRow` → `fmtQty(item.toBuyQuantity, item.unit)` (destacado en contenedor primario).
- **Sección de Conflictos**:
  - *Antes*: `"Cantidad original: ${item.quantity} ${item.unit}"`.
  - *Después*: `ConflictQuantityRow` → `"Cantidad original: " + fmtQtyText(item.quantity, item.unit)` (preservando la unidad real original sin conversión silenciosa).
- **Precios Registrados por Tienda**:
  - *Antes*: `"%.2f %s".format(price.price, price.currency)`.
  - *Después*: `fmtMoney(price.price)` (ej: `"1,49\u00A0€"` con coma decimal en formato español).

### B. `InventoryScreen.kt` (Control de Inventario)
- **Stock Restante**:
  - *Antes*: `"Stock restante: ${item.currentStock} ${item.unit}"`.
  - *Después*: `"Stock restante: " + fmtQty(item.currentStock, item.unit)`.
- **Mínimo Deseado**:
  - *Antes*: `"Mínimo deseado: ${item.minThreshold} ${item.unit}"`.
  - *Después*: `"Mínimo deseado: " + fmtQty(item.minThreshold, item.unit)`.
- **Alerta de Stock Bajo**:
  - *Antes*: `"⚠️ Stock bajo (mínimo: ${item.minThreshold} ${item.unit})"`.
  - *Después*: `"⚠️ Stock bajo (mínimo: " + fmtQty(item.minThreshold, item.unit) + ")"`.
- **Historial de Ajustes**:
  - *Antes*: `"Último ajuste: ${item.history.last().origin} (${item.history.last().amount} ${item.unit}...)"`.
  - *Después*: `"Último ajuste: ... (" + fmtQty(item.history.last().amount, item.unit) + "...)"`.
- **Botón de Prellenado de Necesidad Mensual**:
  - *Antes*: `"Usar necesidad del mes como mínimo (${item.monthlyNeeded} ${item.unit})"`.
  - *Después*: `"Usar necesidad del mes como mínimo (" + fmtQty(item.monthlyNeeded, item.unit) + ")"`.

### C. `IngredientUrlsDialog.kt` (Gestión de URLs de Producto)
- **Tamaño de Paquete**:
  - *Antes*: `"Paquete: ${urlItem.packageQuantity} ${urlItem.packageUnit}"`.
  - *Después*: `"Paquete: " + fmtPack(urlItem.packageQuantity, urlItem.packageUnit)`.
- **Precio Total**:
  - *Antes*: `"Precio: ${urlItem.lastPrice} ${urlItem.currency}"`.
  - *Después*: `"Precio: " + fmtMoney(urlItem.lastPrice)`.
- **Precio por Unidad**:
  - *Antes*: `"Precio/unidad: %.4f %s/%s".format(unitPrice, currency, canonicalUnit)`.
  - *Después*: `"Precio/unidad: " + fmtUnitPrice(unitPrice, canonicalUnit)` (ej: `"0,0020\u00A0€/g"` o `"0,0020\u00A0€/unidad desconocida"` si la unidad es nula).

---

## 2. Qué se hizo
- **Componentes Creados**:
  - `core/ui/QuantityFormat.kt`: Funciones puras `fmtQty`, `fmtQtyText`, `fmtUnitPrice`, `fmtMoney`, `fmtPack` y `scaleUnit`.
  - `features/compras/ShoppingQuantityViews.kt`: Composables `QuantitySummaryRow`, `ConflictQuantityRow` y `UnitPriceLabel`.
  - `QuantityFormatTest.kt`: 14 tests unitarios dedicados a probar las reglas de formateo y escalado.
- **Formateo Irrompible**: Todos los números y sus unidades/monedas quedan unidos mediante el espacio de no separación `U+00A0` (`\u00A0`), impidiendo saltos de línea entre el número y la unidad.
- **Internacionalización**: Coma decimal en formato español (`es-ES`). Escalado automático de `g`→`kg` y `ml`→`l` cuando la cantidad es `>= 1000.0`.
- **Manejo de Casos Ausentes**: Unidad ausente o vacía produce `"(sin unidad)"` (o `"unidad desconocida"` en precios por unidad); valor `null`/`NaN`/infinito/negativo produce `"—"`. Nunca se renderiza un número desnudo.

---

## 3. Decisiones tomadas
- **Organización de Composables Reutilizables**: Se creó `ShoppingQuantityViews.kt` en `features/compras/` para alojar los composables de interfaz gráfica (`QuantitySummaryRow`, `ConflictQuantityRow`, `UnitPriceLabel`), manteniendo la lógica pura de formato aislada en `core/ui/QuantityFormat.kt`.
- **Cero Cambios de Lógica**: No se alteraron ViewModels, repositorios, DAOs ni reglas de cálculo o validación.

---

## 4. Desviaciones del contrato
Ninguna.

## 5. Bloqueos
Ninguno.

---

## 6. Autoevaluación de Criterios de Aceptación
- AC-1: `fmtQty(500.0, "g") == "500 g"` (Verificado en `QuantityFormatTest.kt`).
- AC-2: `fmtQty(1200.0, "g") == "1,2 kg"` (Verificado en `QuantityFormatTest.kt`).
- AC-3: `fmtQty(1500.0, "ml") == "1,5 l"` (Verificado en `QuantityFormatTest.kt`).
- AC-4: `fmtQty(3.0, "ud") == "3 ud"` (Verificado en `QuantityFormatTest.kt`).
- AC-5: `fmtQty(750.0, "ml") == "750 ml"` (Verificado en `QuantityFormatTest.kt`).
- AC-6: Unidad nula/vacía → `"(sin unidad)"` (Verificado en `QuantityFormatTest.kt`).
- AC-7: Valor nulo/NaN → `"—"` (Verificado en `QuantityFormatTest.kt`).
- AC-8: `fmtUnitPrice(0.002, "g") == "0,0020 €/g"` (Verificado en `QuantityFormatTest.kt`).
- AC-9: `fmtUnitPrice` sin unidad → `"0,0020 €/unidad desconocida"` (Verificado en `QuantityFormatTest.kt`).
- AC-10: `fmtPack(1.0, "kg") == "1 kg"` (Verificado en `QuantityFormatTest.kt`).
- AC-11: Separador decimal es coma `,` (Verificado en `QuantityFormatTest.kt`).
- AC-12: `NaN` → `"—"` y cero conserva unidad `"0 g"` (Verificado en `QuantityFormatTest.kt`).
- AC-13: Cantidad legacy String `"1,5"` → `"1,5 l"` y `"1500"` → `"1,5 kg"` (Verificado en `QuantityFormatTest.kt`).
- AC-14: Los tests invocan las funciones de producción directamente (Verificado en `QuantityFormatTest.kt`).
- AC-15: Barrido completo en Compras confirma que no queda ningún número sin unidad (Verificado con `Select-String`).
- AC-16: `assembleDebug` compila sin warnings propios (Verificado en `logs/assembleDebug.log`).
- AC-17: `testDebugUnitTest` pasa con 115 tests unitarios totales (Verificado en `logs/testDebugUnitTest.log`).
- AC-18: Ningún cálculo ni regla de negocio cambió.
