# Ejecución C-GEM-0030-deprecaciones — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0030-deprecaciones |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-27 |
| Rama | feat/pulido-deprecaciones |

## 1. Qué se hizo
- **Remoción de Deprecaciones `Locale` (5 ubicaciones)**:
  Se reemplazaron todas las instancias de constructor deprecado `Locale("es", "ES")` por `Locale.forLanguageTag("es-ES")` en:
  - `MenuFormScreen.kt`
  - `MenuFormViewModel.kt`
  - `MenuListScreen.kt`
  - `MenuDetailScreen.kt`
  - `CalendarDayPicker.kt`

- **Remoción de Deprecaciones `menuAnchor()` (4 ubicaciones)**:
  Se actualizó `Modifier.menuAnchor()` al nuevo overload de Material 3 indicando explícitamente el tipo de ancla:
  - `IngredientUrlsDialog.kt` (Tienda): `MenuAnchorType.PrimaryNotEditable` (campo de lectura/dropdown estricto).
  - `IngredientUrlsDialog.kt` (Unidad): `MenuAnchorType.PrimaryEditable` (campo editable con filtro de autocompletado por teclado).
  - `IngredientSelector.kt`: `MenuAnchorType.PrimaryEditable` (campo editable con autocompletado).
  - `NewIngredientDialog.kt`: `MenuAnchorType.PrimaryNotEditable` (campo de selección estricta).

- **Navegación AutoMirrored (`NavGraph.kt`)**:
  Se actualizó `Icons.Default.List` a `Icons.AutoMirrored.Filled.List` en la barra de navegación inferior.

- **Eliminación de Tests Duplicados (`ShoppingIngredientAggregationTest.kt`)**:
  Se eliminaron exactamente los 3 tests redundantes especificados en la §2.4:
  - `sameIngredientId_differentNames_groupAsOne`
  - `missingCanonicalUnit_producesConflict`
  - `nonConvertibleUnit_isNotSummedIntoGroup`
  Permaneciendo activos e intactos sus equivalentes canónicos:
  - `sameIngredientIdWithDifferentNamesAggregatesIntoSingleGroup`
  - `absentCanonicalUnitProducesConflict`
  - `nonConvertibleUnitProducesConflictAndIsNotSummed`

## 2. Decisiones tomadas
- **Justificación de `MenuAnchorType`**: Se usó `PrimaryNotEditable` para dropdowns de solo lectura donde el texto no es editable libremente (ej: tiendas o categorías), y `PrimaryEditable` para campos donde el usuario puede escribir texto directamente para filtrar las opciones sugeridas (ej: unidades de ingrediente).
- **Reducción Intencionada de Tests**: El conteo total de pruebas unitarias pasó de 98 a 95 de forma limpia e intencionada al remover únicamente las pruebas duplicadas, manteniendo el 100% de la cobertura de la agregación de ingredientes.

## 3. Desviaciones del contrato
Ninguna.

## 4. Bloqueos
Ninguno.

## 5. Autoevaluación de Criterios de Aceptación
- AC-1: El build no emite ningún warning `w:` de deprecación en archivos del proyecto (Verificado en `logs/assembleDebug.log`).
- AC-2: Los 5 `Locale` utilizan `forLanguageTag("es-ES")` (Verificado en el código fuente).
- AC-3: Los 4 `menuAnchor` utilizan el overload con `MenuAnchorType` (Verificado en el código fuente).
- AC-4: `NavGraph` utiliza `Icons.AutoMirrored.Filled.List` (Verificado en `NavGraph.kt`).
- AC-5: Los 3 tests duplicados fueron borrados y sus equivalentes pasan (Verificado en `ShoppingIngredientAggregationTest.kt`).
- AC-6: El conteo total bajó intencionadamente de 98 a 95 (Verificado con el runner de tests).
- AC-7: `assembleDebug` compila limpiamente (Verificado en `logs/assembleDebug.log`).
- AC-8: `testDebugUnitTest` pasa con 95 tests unitarios totales (Verificado en `logs/testDebugUnitTest.log`).
