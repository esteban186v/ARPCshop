# Contrato C-GEM-0011-R1 — Test de filtrado por categoría (AC-4)

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Contrato padre | C-GEM-0011-detalle-confirmacion (APROBADO_CON_OBS) |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-19 |
| Rama de trabajo | feat/spec-002-menu-detalle (la misma, NO crear otra) |

## 1. Objetivo
Cerrar el único hallazgo MAYOR de la auditoría: añadir el test que demuestra que
el selector de recetas filtra estrictamente por categoría de comida (AC-4).

## 2. Alcance
### 2.1 Permitido (único archivo)
- `app/src/test/java/com/arpc/shop/features/planificador/detail/MenuDetailViewModelTest.kt`

### 2.2 Prohibido
- Todo lo demás. Código de producción, entidades, DAOs, repositorios, NavGraph,
  otros tests, review.md, agents/STATUS.md. No mergear a main.

## 3. Implementación requerida

### A. Enriquecer el fake de RecipeRepository
El fake actual devuelve `MutableStateFlow(emptyList())` en `getAllRecipes()`.
Cambiarlo para devolver una lista fija con recetas de categorías distintas, por ejemplo:
- Recipe(id=1, name="Tostadas", category="desayuno", ...)
- Recipe(id=2, name="Lentejas", category="almuerzo", ...)
- Recipe(id=3, name="Zumo", category="bebida", ...)
- Recipe(id=4, name="Yogur", category="desayuno", ...)

Usar los campos reales de la entidad Recipe tal como existe. No modificar la entidad.

### B. Añadir el test
Nombre: `recipePicker_filtersByCategory`

Debe verificar que al pedir recetas para una categoría:
- Se devuelven SOLO las recetas de esa categoría (ids 1 y 4 para "desayuno")
- NO aparece ninguna de otra categoría (ni 2 ni 3)
- El conteo es exactamente 2

### C. No romper los 3 tests existentes
`assignRecipe_callsRepository`, `confirmPreparation_callsRepository`,
`daysWithoutRecipes_countsCorrectly` deben seguir pasando.

## 4. Criterios de aceptación
- [ ] AC-R1: existe el test `recipePicker_filtersByCategory` y pasa
- [ ] AC-R2: el test falla si se elimina el filtro de categoría (verificar mentalmente
  o con una prueba temporal revertida; documentar en report.md)
- [ ] AC-R3: conteo total de tests = 41 (40 previos + 1)
- [ ] AC-R4: `git diff main...HEAD --name-only` añade SOLO el archivo de test
  respecto al estado previo de la rama
- [ ] AC-R5: assembleDebug compila

## 5. Verificación obligatoria
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain
    gradlew :app:assembleDebug --console=plain

Conteo por clase:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 6. Entrega
Actualizar en `agents/gemini/executions/C-GEM-0011-detalle-confirmacion/`:
- report.md (añadir sección R1 con hashes nuevos)
- diff.patch regenerado: git diff main...HEAD --output=<ruta>
- logs/ completos con Out-File -Encoding utf8

PROHIBIDO usar `>` de PowerShell.

## 7. Reglas
1. Un solo archivo de test. Nada más.
2. Si algo bloquea: report.md (Bloqueos) y DETENERSE.
3. Commits en feat/spec-002-menu-detalle. NO tocar main.