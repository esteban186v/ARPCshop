# Contrato C-GEM-0025-R1 — Cablear el cimiento y cubrirlo con tests

| Campo | Valor |
|---|---|
| Contrato padre | C-GEM-0025 (APROBADO_CON_OBS) |
| Agente | Gemini |
| Rama | feat/spec-006-cimiento (la misma) |
| Estado | EMITIDO |

## 1. Objetivo
Que la conversión de unidades funcione en la app real, no solo en tests aislados,
y que el comportamiento nuevo tenga cobertura ejecutada.

## 2. Alcance
### 2.1 Permitido
- features/compras/ShoppingViewModel.kt
- features/compras/ShoppingIngredientAggregation.kt
- core/repository/ShoppingRepository.kt
- core/database/UnitConversionDao.kt
- app/src/test/.../compras/ShoppingIngredientAggregationTest.kt
- app/src/test/.../compras/ShoppingViewModelConversionTest.kt (nuevo)

### 2.2 Prohibido
- Toda pantalla (ShoppingListScreen, InventoryScreen): la UI va en C-GEM-0027
- Entidades y AppDatabase (ya aprobados en 0025)
- features/recetario/**, features/planificador/**, features/home/**
- review.md, agents/STATUS.md
- Nuevas dependencias. Mergear a main.

## 3. Implementación

### A. ShoppingViewModel debe suministrar identidad y unidad canónica
Al construir ShoppingIngredientAmount, pasar:
- ingredientId = ingredient.ingredient.id
- canonicalUnit = ingredient.ingredient.canonicalUnit

### B. ShoppingViewModel debe cargar y pasar las conversiones
Obtener la lista de UnitConversionEntity (universales + específicas) desde
el DAO/repositorio y pasarla a aggregateShoppingIngredients(amounts, conversions).
No llamar a la agregación con el parámetro por defecto.

### C. Endurecer el fallback
En aggregateShoppingIngredients, si canonicalUnit es null o vacío:
marcar el ítem como conflicto en lugar de usar la unidad cruda como objetivo.
Razón: el fallback silencioso anula la conversión y oculta el problema.

### D. Tests de agregación (obligatorio, invocando producción)
Ampliar ShoppingIngredientAggregationTest con al menos:
- 200 g + 1 kg con canonicalUnit="g" y conversiones sembradas → 1200.0, un solo ítem
- cantidad en unidad no convertible → isConflict=true y NO se suma al grupo
- mismo ingredientId con nombres distintos → un solo grupo
- canonicalUnit ausente → conflicto (según §3C)
  Los tests DEBEN llamar a aggregateShoppingIngredients. Prohibido reimplementar
  la lógica dentro del test.

### E. Test de integración del ViewModel
Crear ShoppingViewModelConversionTest con fakes que devuelvan:
- un Ingredient con canonicalUnit="g"
- recetas con 200 g y 1 kg del mismo ingrediente
  Verificar que el estado expuesto contiene UNA línea con 1200.0.

## 4. Criterios de aceptación
- [ ] AC-R1: ShoppingViewModel pasa ingredientId y canonicalUnit reales
- [ ] AC-R2: ShoppingViewModel pasa la lista de conversiones cargada de BD
- [ ] AC-R3: 200 g + 1 kg del mismo ingrediente producen 1200.0 en el estado del ViewModel
- [ ] AC-R4: unidad no convertible queda marcada como conflicto, no sumada
- [ ] AC-R5: canonicalUnit ausente produce conflicto, no conversión silenciosa
- [ ] AC-R6: los tests invocan las funciones de producción directamente
- [ ] AC-R7: assembleDebug compila
- [ ] AC-R8: testDebugUnitTest pasa con ≥70 tests (64 + ≥6 nuevos)
- [ ] AC-R9: changed-files.txt contiene SOLO archivos de 2.1

## 5. Verificación obligatoria
    git diff feat/spec-004-compras...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase (salida literal COMPLETA en report.md, no truncada):
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 6. Migración: verificación real pendiente
MigrationTest está en androidTest y NO lo ejecuta testDebugUnitTest.
Ejecutar en emulador o dispositivo:
gradlew :app:connectedDebugAndroidTest
y adjuntar el log. Si no hay dispositivo disponible: declararlo en Bloqueos
y NO afirmar resultados de migración no ejecutados.

## 7. Entrega
En agents/gemini/executions/C-GEM-0025-cimiento-datos/
- report.md actualizado con sección R1
- changed-files.txt regenerado (Out-File -Encoding utf8, salida completa)
- logs/ completos
  PROHIBIDO generar diff.patch. PROHIBIDO usar `>` de PowerShell.
  Hashes frescos de git log. Push de la rama al terminar.