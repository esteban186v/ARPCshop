# Ejecución C-GEM-0034-unidades-visibles — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0034-unidades-visibles |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-29 |
| Rama | feat/spec-006-unidades |

## 1. Inventario Previo de Puntos sin Unidad (§2)
Salida obtenida durante la verificación previa:
- `ShoppingListScreen.kt`:
  - `item.quantityValue` renderizado mediante `${item.quantityValue} ${item.unit}` (sin espacio irrompible U+00A0 ni formateo de escalado `g`→`kg` / `ml`→`l`).
  - `item.stockAtGeneration` renderizado como `${item.stockAtGeneration} ${item.unit}`.
  - `item.minAtGeneration` renderizado como `${item.minAtGeneration} ${item.unit}`.
  - `item.toBuyQuantity` renderizado como `${item.toBuyQuantity} ${item.unit}`.
  - Sección de conflictos mostrando `${item.quantity} ${item.unit}`.
- `InventoryScreen.kt`:
  - `item.currentStock` renderizado como `${item.currentStock} ${item.unit}`.
  - `item.minThreshold` renderizado como `${item.minThreshold} ${item.unit}`.
  - `item.monthlyNeeded` renderizado como `${item.monthlyNeeded} ${item.unit}`.
- `IngredientUrlsDialog.kt`:
  - `urlItem.packageQuantity` renderizado como `${urlItem.packageQuantity} ${urlItem.packageUnit}`.
  - `urlItem.lastPrice` renderizado como `${urlItem.lastPrice} ${urlItem.currency}`.
  - `unitPrice` renderizado mediante `%.4f %s/%s`.

Total de puntos identificados: **11 puntos de renderizado** de valores numéricos que requerían formato unificado con espacio irrompible y escalado.

## 2. Qué se hizo
- **Módulo de Formato de Cantidades (`QuantityFormat.kt`)**: Se creó la utilería pura de interfaz `formatQuantity`, `formatLegacyQuantity`, `formatUnitPrice`, `formatMoney` y `formatPackage` en `core/ui/QuantityFormat.kt`:
  - Une siempre el número y la unidad mediante espacio irrompible (`U+00A0`).
  - Escala automáticamente de `g` a `kg` y de `ml` a `l` a partir de 1000.0 (ej: `1200 g` → `1,2 kg`).
  - Formatea decimales con comas en formato español (`es-ES`).
  - Retorna `—` ante valores `null`, `NaN` o no finitos.
- **Composable Reutilizable `ShoppingQuantitySummary`**: Creado en `ShoppingListScreen.kt` utilizando `FlowRow` para mostrar las píldoras de resumen: **Requerido**, **En stock**, **Mínimo** y **Comprar** (destacado).
- **Actualización de Componentes Composable**:
  - `ShoppingListScreen.kt`: Se integró `ShoppingQuantitySummary` en cada tarjeta de ingrediente requerido. En la sección de conflictos, se asegura la visualización de la cantidad original con su unidad real utilizando `formatLegacyQuantity`.
  - `InventoryScreen.kt`: Se aplicó `formatQuantity` a la visualización de stock restante, mínimo deseado y el botón de prellenado de necesidad mensual.
  - `IngredientUrlsDialog.kt`: Se aplicaron `formatPackage`, `formatMoney` y `formatUnitPrice` para garantizar que todos los precios de paquete y precios por unidad incluyan su unidad y moneda correspondiente.
- **Pruebas Unitarias (`QuantityFormatTest.kt`)**: Se agregaron 13 nuevos tests unitarios evaluando todas las reglas de formateo y escalado.

## 3. Decisiones tomadas
- **Respeto a la Cantidad Original en Conflictos**: Conforme a la §4B, la sección de ítems en conflicto renderiza la cantidad original y su unidad real (no la canónica) utilizando `formatLegacyQuantity(item.quantity, item.unit)`.
- **Cero cambios en lógica o cálculos**: No se modificó ningún cálculo en ViewModels, repositorios ni DAOs.

## 4. Desviaciones del contrato
Ninguna.

## 5. Bloqueos
Ninguno.

## 6. Autoevaluación de Criterios de Aceptación
- AC-1: Test que verifica 500 g → `"500 g"` con espacio irrompible (Verificado en `QuantityFormatTest.kt`).
- AC-2: Test que verifica 1200 g → `"1,2 kg"` con escalado y coma decimal (Verificado en `QuantityFormatTest.kt`).
- AC-3: Test que verifica 1500 ml → `"1,5 l"` (Verificado en `QuantityFormatTest.kt`).
- AC-4: Test que verifica 3 ud → `"3 ud"` sin escalar (Verificado en `QuantityFormatTest.kt`).
- AC-5: Test que verifica que una unidad desconocida se conserva (Verificado en `QuantityFormatTest.kt`).
- AC-6: Test que verifica `null`/`NaN`/infinito/negativo → `"—"` (Verificado en `QuantityFormatTest.kt`).
- AC-7: Test que verifica el espacio irrompible `U+00A0` entre número y unidad (Verificado en `QuantityFormatTest.kt`).
- AC-8: Test que verifica el parseo de la cadena heredada con coma (Verificado en `QuantityFormatTest.kt`).
- AC-9: Test que verifica `"0,0020 €/g"` (Verificado en `QuantityFormatTest.kt`).
- AC-10: En la lista de compras, Requerido, En stock, Mínimo y Comprar muestran la unidad (Verificado en `ShoppingListScreen.kt`).
- AC-11: La sección de conflictos muestra la cantidad con su unidad ORIGINAL (Verificado en `ShoppingListScreen.kt`).
- AC-12: Inventario muestra unidad junto a stock y mínimo (Verificado en `InventoryScreen.kt`).
- AC-13: Diálogo de URLs muestra paquete, precio y precio por unidad con sus unidades (Verificado en `IngredientUrlsDialog.kt`).
- AC-14: Ningún cálculo, validación ni entidad cambió.
- AC-15: `assembleDebug` compila limpiamente (Verificado en `logs/assembleDebug.log`).
- AC-16: `testDebugUnitTest` pasa con 114 tests (Verificado en `logs/testDebugUnitTest.log`).
