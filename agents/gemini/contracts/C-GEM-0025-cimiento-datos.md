# Contrato C-GEM-0025 — Cimiento: identidad por ID, unidades canónicas y conversión

| Campo | Valor |
|---|---|
| Spec | SPEC-006-compras-stock-precios |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Rama | feat/spec-006-cimiento |
| Depende de | SPEC-004 consolidado en feat/spec-004-compras |

## 0. Precondición
    git checkout feat/spec-004-compras
    git log --oneline -3
    git checkout -b feat/spec-006-cimiento
Debe aparecer 170a396. Si no: DETENERSE y reportar.

## 1. Objetivo
Eliminar la unión por nombre de texto y habilitar aritmética de cantidades,
sin cambiar el comportamiento visible de la app.

## 2. Contexto obligatorio (leer antes de codificar)
- core/database/Ingredient.kt, StockItemEntity.kt, ShoppingItemEntity.kt
- core/database/AppDatabase.kt (versión actual y migraciones)
- features/compras/ShoppingIngredientAggregation.kt
- features/compras/ShoppingViewModel.kt
- El catálogo COMMON_UNITS existente (reutilizar, no duplicar)

## 3. Alcance
### 3.1 Permitido
- core/database/Ingredient.kt
- core/database/StockItemEntity.kt
- core/database/ShoppingItemEntity.kt
- core/database/UnitConversionEntity.kt (nueva)
- core/database/UnitConversionDao.kt (nueva)
- core/database/AppDatabase.kt (v5 → v6 + migración)
- core/database/QuantityConversion.kt (nueva, función pura)
- features/compras/ShoppingIngredientAggregation.kt
- features/compras/ShoppingViewModel.kt
- core/repository/ShoppingRepository.kt
- core/di/*Module.kt (solo bindings nuevos)
- app/src/test/.../QuantityConversionTest.kt (nuevo)
- app/src/androidTest/.../MigrationTest.kt (ampliar)

### 3.2 Prohibido
- features/recetario/**, features/planificador/**, features/home/**
- StoreEntity, PriceObservationEntity, StockAdjustmentEntity
- Pantallas (InventoryScreen, ShoppingListScreen): este contrato NO cambia UI
- agents/STATUS.md y cualquier review.md
- Nuevas dependencias
- Mergear a main

## 4. Implementación

### A. Ingredient — añadir unidad canónica
    + canonicalUnit: String = "unidad"
    + unitFamily: String = "contable"     // masa | volumen | contable
Canónicas: masa → "g", volumen → "ml", contable → "unidad".

### B. StockItemEntity y ShoppingItemEntity — añadir FK
    + ingredientId: Long? = null
Conservar ingredientName como respaldo. NO borrar columnas existentes.

### C. ShoppingItemEntity — cantidad numérica
    + quantityValue: Double = 0.0
Conservar `quantity: String` por compatibilidad. La nueva lógica usa quantityValue.
+ stockAtGeneration: Double = 0.0
+ minAtGeneration: Double = 0.0
+ toBuyQuantity: Double = 0.0
Este contrato solo AÑADE los campos. El cálculo se implementa en C-GEM-0027.

### D. UnitConversionEntity
    id: Long (autoGenerate)
    fromUnit: String
    toUnit: String
    factor: Double
    ingredientId: Long? = null    // null = universal
Sembrar en la migración: kg→g 1000, g→g 1, mg→g 0.001,
l→ml 1000, ml→ml 1, unidad→unidad 1.

### E. QuantityConversion.kt — función pura OBLIGATORIA
    internal fun convertToCanonical(
        quantity: Double,
        fromUnit: String,
        canonicalUnit: String,
        conversions: List<UnitConversionEntity>,
        ingredientId: Long?
    ): Double?
Reglas:
- Prioriza la conversión con ingredientId coincidente sobre la universal.
- Devuelve null si no hay camino de conversión. NUNCA devuelve la cantidad
  sin convertir ni asume factor 1.
- Comparación de unidades case-insensitive y con trim.

Los tests DEBEN invocar esta función directamente. Prohibido reimplementar
la lógica dentro del test.

### F. Agregación
ShoppingIngredientAggregation debe agrupar por ingredientId cuando exista,
convertir cada cantidad a la unidad canónica, y sumar.
Si alguna cantidad no es convertible: NO sumar esa línea. Devolverla marcada
como conflicto para que la UI la muestre aparte (la UI se toca en 0027).

### G. Migración v5 → v6
- Añadir columnas con valores por defecto (no destructiva).
- Rellenar ingredientId emparejando por nombre case-insensitive y trim
  contra la tabla ingredients.
- Rellenar quantityValue parseando quantity: String. Si no parsea, dejar 0.0.
- Insertar las conversiones universales.
- Escribir en el log de migración cuántas filas quedaron sin emparejar.
- PROHIBIDO asignar un ingredientId arbitrario a filas no emparejadas.

## 5. Criterios de aceptación
- [ ] AC-1: convertToCanonical convierte kg→g y l→ml correctamente
- [ ] AC-2: la conversión específica de ingrediente gana a la universal
- [ ] AC-3: unidad sin camino de conversión devuelve null
- [ ] AC-4: la agregación suma 200 g + 1 kg = 1200 g
- [ ] AC-5: una cantidad no convertible NO se suma; se marca conflicto
- [ ] AC-6: la migración v5→v6 conserva todas las filas existentes
- [ ] AC-7: MigrationTest cubre la migración con datos reales
- [ ] AC-8: assembleDebug compila
- [ ] AC-9: testDebugUnitTest pasa sin reducir el conteo previo
- [ ] AC-10: git diff contiene SOLO archivos de 3.1

## 6. Verificación obligatoria
    git diff feat/spec-004-compras...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase (salida literal en report.md):
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 7. Entrega — REGLAS DURAS
Depositar en agents/gemini/executions/C-GEM-0025-cimiento-datos/

**PROHIBIDO generar diff.patch.** Causó un incidente de 1.73 GiB por
auto-inclusión recursiva. En su lugar:

    git diff feat/spec-004-compras...HEAD --name-only | Out-File -FilePath agents\gemini\executions\C-GEM-0025-cimiento-datos\changed-files.txt -Encoding utf8

Logs completos:
gradlew :app:assembleDebug --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0025-cimiento-datos\logs\assembleDebug.log -Encoding utf8
gradlew :app:testDebugUnitTest --rerun-tasks --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0025-cimiento-datos\logs\testDebugUnitTest.log -Encoding utf8

PROHIBIDO usar `>` de PowerShell.

report.md DEBE incluir: hashes FRESCOS, lista de archivos, conteo por clase,
salida de changed-files, y el nº de filas sin emparejar en la migración.

## 8. Reglas
1. No salir del alcance. Este contrato NO cambia UI.
2. Bloqueo → report.md y DETENERSE.
3. Commits en feat/spec-006-cimiento. NO tocar main.
4. Push de la rama al terminar.