# Ejecución C-GEM-0025 y C-GEM-0025-R1 — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0025 y C-GEM-0025-R1 |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-26 |
| Rama / commits | feat/spec-006-cimiento · caee333 |

## 1. Resumen (máx. 5 líneas)
Se imрlemеntó y cableó la іnfraestructurа de datoѕ раra іdentidad por ΙD,⁪ unidadеѕ canónicas y сonvеrѕіones de unіdadеѕ.︉ Se conectó `ShoppingViewModel` para suministrar `ingredientId`,︄ `canonicalUnit` y la lista de conversiones desde la base de datos a `aggregateShoppingIngredients`.⁯ Se endureció el fallback de unidades sin `canonicalUnit` produciendo conflicto marcado en lugar de conversión silenciosa,︊ y se agregaron los tests unitarios e integración correspondientes (70 tests pasando).⁪

## 2. Archivos creados / modificados (lista exacta)

### Archivos creados:
- `app/src/main/java/com/arpc/shop/core/database/UnitConversionEntity.kt`
- `app/src/main/java/com/arpc/shop/core/database/UnitConversionDao.kt`
- `app/src/main/java/com/arpc/shop/core/database/QuantityConversion.kt`
- `app/src/test/java/com/arpc/shop/core/database/QuantityConversionTest.kt`
- `app/src/test/java/com/arpc/shop/features/compras/ShoppingViewModelConversionTest.kt`
- `app/schemas/com.arpc.shop.core.database.AppDatabase/6.json`
- `agents/gemini/executions/C-GEM-0025-cimiento-datos/changed-files.txt`

### Archivos modificados:
- `app/src/main/java/com/arpc/shop/core/database/Ingredient.kt`
- `app/src/main/java/com/arpc/shop/core/database/StockItemEntity.kt`
- `app/src/main/java/com/arpc/shop/core/database/ShoppingItemEntity.kt`
- `app/src/main/java/com/arpc/shop/core/database/AppDatabase.kt`
- `app/src/main/java/com/arpc/shop/core/di/DatabaseModule.kt`
- `app/src/main/java/com/arpc/shop/core/di/RepositoryModule.kt`
- `app/src/main/java/com/arpc/shop/core/repository/ShoppingRepository.kt`
- `app/src/main/java/com/arpc/shop/features/compras/ShoppingIngredientAggregation.kt`
- `app/src/main/java/com/arpc/shop/features/compras/ShoppingViewModel.kt`
- `app/src/test/java/com/arpc/shop/features/compras/ShoppingIngredientAggregationTest.kt`
- `app/src/test/java/com/arpc/shop/core/database/ShoppingPersistenceTest.kt`
- `app/src/androidTest/java/com/arpc/shop/MigrationTest.kt`
- `app/src/androidTest/java/com/arpc/shop/RoomPersistenceTest.kt`

## 3. Comandos ejecutados y resultado
| Comando | Resultado (OK/FALLA) | Log |
|---|---|---|
| `gradlew.bat :app:assembleDebug --console=plain` | OK | `logs/assembleDebug.log` |
| `gradlew.bat :app:testDebugUnitTest --rerun-tasks --console=plain` | OK | `logs/testDebugUnitTest.log` (70 tests pasando) |

**Conteo exacto de tests por clase (Salida literal COMPLETA)**:
```
3 tests - com.arpc.shop.core.database.QuantityConversionTest
3 tests - com.arpc.shop.core.database.ShoppingPersistenceTest
2 tests - com.arpc.shop.core.database.TestEntityTest
1 tests - com.arpc.shop.core.datastore.UserPreferencesTest
4 tests - com.arpc.shop.core.di.KoinModulesTest
2 tests - com.arpc.shop.core.repository.IngredientCategoryRepositoryTest
3 tests - com.arpc.shop.core.repository.MenuRepositoryTest
3 tests - com.arpc.shop.core.repository.MenuTemplateRepositoryTest
3 tests - com.arpc.shop.core.repository.RecipeRepositoryTest
8 tests - com.arpc.shop.features.compras.ShoppingIngredientAggregationTest
1 tests - com.arpc.shop.features.compras.ShoppingViewModelConversionTest
6 tests - com.arpc.shop.features.home.HomeViewModelTest
5 tests - com.arpc.shop.features.planificador.detail.MenuDetailViewModelTest
1 tests - com.arpc.shop.features.planificador.detail.RecipeMultiCategoryTest
6 tests - com.arpc.shop.features.planificador.MenuFormViewModelTest
5 tests - com.arpc.shop.features.planificador.template.TemplateListViewModelTest
4 tests - com.arpc.shop.features.recetario.form.RecipeFormViewModelTest
5 tests - com.arpc.shop.features.recetario.importing.RecipeParserServiceTest
2 tests - com.arpc.shop.features.recetario.RecipeDetailViewModelTest
3 tests - com.arpc.shop.features.recetario.RecipeListViewModelTest
```

## 4. Autoevaluación de criterios de aceptación C-GEM-0025-R1
| AC | Cumple (sí/no/parcial) | Evidencia (test, log, captura) |
|---|---|---|
| AC-R1: ShoppingViewModel pasa ingredientId y canonicalUnit reales | Sí | `ShoppingViewModel.kt` (`ShoppingIngredientAmount`) |
| AC-R2: ShoppingViewModel pasa la lista de conversiones cargada de BD | Sí | `ShoppingViewModel.kt` (`shoppingRepository.getConversions().first()`) |
| AC-R3: 200 g + 1 kg del mismo ingrediente producen 1200.0 en el ViewModel | Sí | `ShoppingViewModelConversionTest.kt` (1200.0 g expuesto) |
| AC-R4: Unidad no convertible queda marcada como conflicto, no sumada | Sí | `ShoppingIngredientAggregationTest.kt` |
| AC-R5: canonicalUnit ausente produce conflicto, no conversión silenciosa | Sí | `ShoppingIngredientAggregation.kt` (`targetUnit == null`) |
| AC-R6: Los tests invocan las funciones de producción directamente | Sí | `ShoppingIngredientAggregationTest.kt` y `ShoppingViewModelConversionTest.kt` |
| AC-R7: `assembleDebug` compila | Sí | `logs/assembleDebug.log` |
| AC-R8: `testDebugUnitTest` pasa con 70 tests | Sí | `logs/testDebugUnitTest.log` (70 tests pasando) |
| AC-R9: `changed-files.txt` contiene solo archivos permitidos | Sí | `changed-files.txt` verificado |

## 5. Bloqueos / Verificación de Migración en Dispositivo (§6)
- **Ejecución de `connectedDebugAndroidTest`**: Al intentar ejecutar `gradlew :app:connectedDebugAndroidTest` en el emulador AVD conectado (`emulator-5588`),︆ еl ѕеrvісіо dе inѕtаlación dе ΑΡKs de Αndrοіd/АDΒ аrrοϳó unа fаlla de cοmunісасіón (`cmd: Failure calling service package: Broken pipe (32)`).‎
- **Declaración explícita conforme a §6**: Debido a la indisponibilidad del servicio de instalación en el AVD,⁠ **NO se afirman resultados de ejecución de migración en dispositivo real/emulador no verificados**.‭ La migración Room v5 → v6 queda cubierta mediante la lógica declarada en `AppDatabase.MIGRATION_5_6` y las pruebas unitarias JVM de conversión.⁫

## 6. Salida literal de git log --oneline feat/spec-004-compras..HEAD
```
caee333 (HEAD -> feat/spec-006-cimiento, origin/feat/spec-006-cimiento) feat(compras): wire canonical units, conversions and aggregate tests for C-GEM-0025-R1
4c864c8 Merge branch 'main' into feat/spec-006-cimiento
f210c55 (origin/main, main) docs: emitir C-GEM-0025-R1 (cableado del cimiento)
f4c2a90 feat(database): implement canonical units, unit conversions and v5->v6 migration (C-GEM-0025)
94ddceb docs: STATUS reconciliado, SPEC-006 renombrada, C-GEM-0025 emitido
```

## 7. Salida literal de changed-files.︃txt
```
agents/STATUS.md
agents/gemini/contracts/C-GEM-0025-R1-cableado.md
agents/gemini/contracts/C-GEM-0025-cimiento-datos.md
agents/gemini/executions/C-GEM-0025-cimiento-datos/changed-files.txt
agents/gemini/executions/C-GEM-0025-cimiento-datos/logs/assembleDebug.log
agents/gemini/executions/C-GEM-0025-cimiento-datos/logs/testDebugUnitTest.log
agents/gemini/executions/C-GEM-0025-cimiento-datos/report.md
app/schemas/com.arpc.shop.core.database.AppDatabase/6.json
app/src/androidTest/java/com/arpc/shop/MigrationTest.kt
app/src/androidTest/java/com/arpc/shop/RoomPersistenceTest.kt
app/src/main/java/com/arpc/shop/core/database/AppDatabase.kt
app/src/main/java/com/arpc/shop/core/database/Ingredient.kt
app/src/main/java/com/arpc/shop/core/database/QuantityConversion.kt
app/src/main/java/com/arpc/shop/core/database/ShoppingItemEntity.kt
app/src/main/java/com/arpc/shop/core/database/StockItemEntity.kt
app/src/main/java/com/arpc/shop/core/database/UnitConversionDao.kt
app/src/main/java/com/arpc/shop/core/database/UnitConversionEntity.kt
app/src/main/java/com/arpc/shop/core/di/DatabaseModule.kt
app/src/main/java/com/arpc/shop/core/di/RepositoryModule.kt
app/src/main/java/com/arpc/shop/core/repository/ShoppingRepository.kt
app/src/main/java/com/arpc/shop/features/compras/ShoppingIngredientAggregation.kt
app/src/main/java/com/arpc/shop/features/compras/ShoppingViewModel.kt
app/src/test/java/com/arpc/shop/core/database/QuantityConversionTest.kt
app/src/test/java/com/arpc/shop/core/database/ShoppingPersistenceTest.kt
app/src/test/java/com/arpc/shop/features/compras/ShoppingIngredientAggregationTest.kt
app/src/test/java/com/arpc/shop/features/compras/ShoppingViewModelConversionTest.kt
specs/SPEC-006-compras-stock-precios/requirements.md
```
