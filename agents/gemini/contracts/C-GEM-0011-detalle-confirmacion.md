# Contrato C-GEM-0011 — Detalle de menú, asignación filtrada, confirmación y alertas

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Tareas | T-005, T-006, T-011 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-19 |
| Rama de trabajo | feat/spec-002-menu-detalle |
| Depende de | C-GEM-0009 (modelo) ✅ · C-GEM-0010 + R1 (lista/form) ✅ |

## 0. Precondición de rama (obligatoria, verificar ANTES de escribir código)

Ejecutar y pegar la salida en report.md:

    git checkout main
    git log --oneline -5
    git branch --show-current

Los commits 56dd26e y 26cc8b2 (C-GEM-0010-R1) DEBEN aparecer en el log de main.
Si no aparecen: DETENERSE y reportar en Bloqueos. No crear la rama.

Si están, crear la rama:

    git checkout -b feat/spec-002-menu-detalle

## 1. Objetivo

Implementar la pantalla de detalle de menú: visualización de días y comidas, asignación
de recetas filtradas por categoría de comida, confirmación de preparación con timestamp,
indicador visual preparado/pendiente, y alerta de días sin recetas asignadas.

## 2. Contexto mínimo obligatorio (leer ANTES de escribir código)

- `specs/SPEC-002-planificador/requirements.md` → AC-4, AC-6, AC-7, AC-8, AC-10, AC-14
- `specs/SPEC-002-planificador/design.md` → sección 2 (relaciones) y 3 (navegación)
- `app/src/main/java/com/arpc/shop/core/database/MenuMeal.kt`
- `app/src/main/java/com/arpc/shop/core/database/MenuMealWithRecipe.kt`
- `app/src/main/java/com/arpc/shop/core/database/MenuMealWithPreparation.kt`
- `app/src/main/java/com/arpc/shop/core/database/MenuWithDays.kt`
- `app/src/main/java/com/arpc/shop/core/repository/MenuRepository.kt`
- `app/src/main/java/com/arpc/shop/core/repository/RecipeRepository.kt`
- `app/src/main/java/com/arpc/shop/navigation/NavGraph.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/MenuListScreen.kt`

## 3. Alcance

### 3.1 Permitido (única lista de archivos que puede crear o modificar)

- `app/src/main/java/com/arpc/shop/features/planificador/detail/MenuDetailViewModel.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/detail/MenuDetailScreen.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/detail/RecipePickerDialog.kt`
- `app/src/main/java/com/arpc/shop/navigation/NavGraph.kt`
  → SOLO para conectar el destino menu_detail/{menuId} y la navegación a recipe_detail.
  Prohibido modificar otras rutas existentes.
- `app/src/main/java/com/arpc/shop/core/di/PlanificadorModule.kt`
  → SOLO para registrar MenuDetailViewModel.
- `app/src/test/java/com/arpc/shop/features/planificador/detail/MenuDetailViewModelTest.kt`

### 3.2 Prohibido

- `features/home/HomeScreen.kt` y `features/home/HomeViewModel.kt` → reservado a C-GEM-0012.
- `MenuListScreen.kt`, `MenuListViewModel.kt`, `MenuFormScreen.kt`, `MenuFormViewModel.kt`
  → aprobados en C-GEM-0010. No se tocan.
- Entidades, DAOs y repositorios (`core/database/`, `core/repository/`) → aprobados en
  C-GEM-0009. Si necesitas cambiarlos, DETENERSE y reportar en Bloqueos.
- Plantillas de menú → reservado a C-GEM-0013.
- `agents/STATUS.md` y cualquier `review.md` → artefactos exclusivos del auditor.
- Agregar dependencias o cambiar versiones.
- Mergear a main.

## 4. Detalles de Implementación

### A. MenuDetailViewModel

- Recibe `menuId: Long` (vía SavedStateHandle o parámetro de fábrica en Koin).
- Expone `StateFlow<MenuDetailUiState>` con:
    - `menu: Menu?`
    - `days: List<MenuDayWithMeals>` ordenados por fecha ascendente
    - `daysWithoutRecipes: Int` (días que tienen 0 comidas con receta asignada)
    - `isLoading: Boolean`
- Fuente: `MenuRepository.obtenerMenuConDias(menuId)`.
- Funciones:
    - `assignRecipe(menuMealId: Long, recipeId: Long)` → MenuRepository.asignarRecetaACcomida
    - `clearRecipe(menuMealId: Long)` → solo si el repositorio ya expone esa operación;
      si no existe, NO crearla: reportar en Bloqueos y dejar la función fuera.
    - `confirmPreparation(menuMealId: Long, confirmed: Boolean)` →
      MenuRepository.confirmarPreparacion (debe registrar timestamp)
    - `loadRecipesForCategory(category: String): Flow<List<Recipe>>` →
      usa la API existente de RecipeRepository; no añadir métodos al repositorio.

### B. MenuDetailScreen

- `TopAppBar` con el nombre del menú y rango de fechas.
- **Banner de alerta (AC-14)**: si `daysWithoutRecipes > 0`, mostrar tarjeta visible
  arriba con texto: "Hay N día(s) sin recetas asignadas." Si es 0, no mostrar banner.
- Lista de días (LazyColumn). Cada día:
    - Encabezado con fecha formateada y nombre del día de semana.
    - Las 6 comidas en orden fijo: **desayuno, almuerzo, merienda, cena, postre, bebida**.
      (Orden de presentación decidido aquí; no reordenar por criterio propio.)
    - Cada fila de comida muestra:
        - Etiqueta del tipo de comida.
        - Nombre de la receta asignada, o "Sin asignar" si está vacía.
        - Indicador de preparación (AC-10): `Icons.Default.CheckCircle` verde si confirmada,
          `Icons.Default.RadioButtonUnchecked` gris si pendiente.
        - Control para confirmar/desconfirmar (Checkbox o Switch) → `confirmPreparation`.
        - Al tocar el nombre de la receta asignada → navegar a `recipe_detail/{recipeId}` (AC-7).
        - Al tocar la fila vacía o un acción "Asignar" → abrir `RecipePickerDialog`.

### C. RecipePickerDialog (AC-4)

- Recibe `mealType: String` (la categoría de la comida que se está asignando).
- Muestra **solo** recetas cuya `category` coincide con `mealType`. Filtrado estricto.
- Campo de búsqueda por nombre (filtro adicional sobre el mismo conjunto ya filtrado).
- Si no hay recetas de esa categoría: mensaje
  "No tienes recetas de tipo {mealType}. Crea una en el recetario."
  con botón que navegue a `recipes_list`. No permitir crear receta desde aquí.
- Al seleccionar una receta → `assignRecipe(menuMealId, recipeId)` y cerrar el diálogo.
- Incluir las variantes en el listado si la API del repositorio ya las devuelve;
  no añadir consultas nuevas.

### D. NavGraph

- Destino `menu_detail/{menuId}` con argumento Long.
- Navegación desde `MenuListScreen` ya existente hacia el detalle (si el callback ya
  está previsto en MenuListScreen, conectarlo sin modificar ese archivo; si requiere
  modificarlo, DETENERSE y reportar en Bloqueos).
- Navegación desde el detalle a `recipe_detail/{recipeId}` (ruta ya existente).

### E. Ambigüedad conocida — resolver leyendo, no inventando

C-GEM-0009 reportó que `crearMenu` genera `MenuMeal` automáticamente como slots vacíos.
El design declaró `MenuMeal.recipeId: Long` (FK, no nullable).

**Antes de implementar, leer `MenuMeal.kt` y `MenuMealWithRecipe.kt` y reportar en
report.md sección 2 cuál es la firma real** (recipeId nullable, Long?, o centinela 0).
Adaptar la UI a lo que exista. NO modificar la entidad. Si la firma impide representar
slots vacíos, DETENERSE y reportar en Bloqueos.

## 5. Entregables

- [ ] `MenuDetailViewModel.kt`, `MenuDetailScreen.kt`, `RecipePickerDialog.kt`
- [ ] `NavGraph.kt` con el destino conectado
- [ ] `PlanificadorModule.kt` con el ViewModel registrado
- [ ] `MenuDetailViewModelTest.kt` con al menos estos casos:
    - asignar receta a una comida actualiza el estado
    - el picker de una categoría NO devuelve recetas de otra categoría
    - confirmar preparación invoca el repositorio con el flag correcto
    - `daysWithoutRecipes` cuenta correctamente días con 0 recetas
- [ ] `report.md` + `diff.patch` + `logs/` (ver sección 8)

## 6. Criterios de aceptación

- [ ] AC-4: al asignar una comida, el picker muestra solo recetas de esa categoría
- [ ] AC-6: el detalle muestra días, comidas y recetas asignadas
- [ ] AC-7: tocar una receta asignada navega a su detalle
- [ ] AC-8: marcar como preparada registra la confirmación con timestamp
- [ ] AC-10: indicador visual distingue preparado de pendiente
- [ ] AC-14: banner de alerta cuando hay días sin recetas asignadas
- [ ] AC-Build: `gradlew :app:assembleDebug` compila
- [ ] AC-Test: `gradlew :app:testDebugUnitTest` pasa, sin reducir el conteo previo
- [ ] AC-Scope: `git diff main...HEAD --name-only` contiene SOLO archivos de 3.1
  más los entregables de la sección 8

## 7. Verificación obligatoria

    git diff main...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo exacto de tests por clase (pegar salida en report.md):

    Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 8. Entrega y formato de artefactos (REGLAS DURAS)

Depositar en: `agents/gemini/executions/C-GEM-0011-detalle-confirmacion/`

**PROHIBIDO usar `>` de PowerShell para escribir cualquier archivo del repo.**
Genera UTF-16LE y corrompe los artefactos. Ya ocurrió en C-GEM-0010.

Formato obligatorio:

    git diff main...HEAD --output=agents/gemini/executions/C-GEM-0011-detalle-confirmacion/diff.patch

    gradlew :app:assembleDebug --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0011-detalle-confirmacion\logs\assembleDebug.log -Encoding utf8

    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0011-detalle-confirmacion\logs\testDebugUnitTest.log -Encoding utf8

Los logs deben contener la salida COMPLETA, no un resumen de 2 líneas.

report.md debe incluir:
- Campo "Rama / commits" con hashes reales (`git log --oneline main..HEAD`)
- Sección 2: lista exacta de archivos + firma real de MenuMeal.recipeId
- Sección 5: desviaciones honestas. "Ninguna" se verifica contra el diff, no se declara.

## 9. Reglas de ejecución

1. No salir del alcance 3.1. Nada de refactors oportunistas.
2. Si algo bloquea: documentarlo en report.md (Bloqueos) y DETENERSE.
3. Ambigüedad → preguntar en report.md. Prohibido inventar requisitos en silencio.
4. Commits pequeños en `feat/spec-002-menu-detalle`. NO tocar main.
5. No agregar dependencias ni cambiar versiones.
6. No crear ni editar `review.md` ni `agents/STATUS.md`.