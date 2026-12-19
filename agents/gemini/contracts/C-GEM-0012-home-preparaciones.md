# Contrato C-GEM-0012 — HomeScreen con preparaciones del día

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Tareas | T-007, T-008 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-19 |
| Rama de trabajo | feat/spec-002-home |
| Depende de | C-GEM-0009 ✅ · C-GEM-0010+R1 ✅ · C-GEM-0011+R1 ✅ |

## 0. Precondición de rama (verificar ANTES de escribir código)

    git checkout main
    git log --oneline -3
    git branch --show-current

El commit 542d82d DEBE aparecer en main. Si no: DETENERSE y reportar en Bloqueos.
Si está, crear la rama:

    git checkout -b feat/spec-002-home

Pegar la salida FRESCA de git log en report.md. Prohibido copiar hashes de entregas anteriores.

## 1. Objetivo

Mostrar en la pantalla de inicio las preparaciones del día actual según los menús
planificados, con confirmación interactiva, indicador de estado y acceso al planificador.
Corregir el mojibake visible en HomeScreen.

## 2. Contexto mínimo obligatorio (leer antes de codificar)

- `specs/SPEC-002-planificador/requirements.md` → AC-9, AC-10, AC-15
- `app/src/main/java/com/arpc/shop/features/home/HomeScreen.kt`
- `app/src/main/java/com/arpc/shop/features/home/HomeViewModel.kt`
- `app/src/main/java/com/arpc/shop/core/repository/MenuRepository.kt`
- `app/src/main/java/com/arpc/shop/core/database/MenuMealWithPreparation.kt`
- `app/src/main/java/com/arpc/shop/core/database/MenuMealDao.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/detail/MenuDetailViewModel.kt`
  (contiene FIXED_MEAL_ORDER, reutilizar el mismo orden)
- `app/src/main/java/com/arpc/shop/navigation/NavGraph.kt`

## 3. Alcance

### 3.1 Permitido
- `app/src/main/java/com/arpc/shop/features/home/HomeViewModel.kt`
- `app/src/main/java/com/arpc/shop/features/home/HomeScreen.kt`
- `app/src/main/java/com/arpc/shop/navigation/NavGraph.kt`
  → SOLO la llamada a HomeScreen y el acceso a menu_list. No modificar otras rutas.
- `app/src/main/java/com/arpc/shop/core/di/RecetarioModule.kt` y/o `PlanificadorModule.kt`
  → SOLO para registrar/actualizar las dependencias de HomeViewModel.
- `app/src/test/java/com/arpc/shop/features/home/HomeViewModelTest.kt`

### 3.2 Permiso condicional (única excepción)
- `app/src/main/java/com/arpc/shop/core/database/MenuMealDao.kt`
  → SOLO si se demuestra que el filtro de "día actual" es incorrecto.
  → Obligatorio: añadir un test con timestamps epoch-millis reales que falle antes
  del arreglo y pase después. Documentar en report.md sección 5 como desviación
  controlada, con la query anterior y la nueva.
  → Si el filtro ya es correcto: NO tocar el archivo.

### 3.3 Prohibido
- `features/planificador/**` (aprobado en 0010 y 0011)
- `features/recetario/**`
- Entidades, otros DAOs, repositorios
- Plantillas de menú (reservado a C-GEM-0013)
- `agents/STATUS.md` y cualquier `review.md`
- Nuevas dependencias o cambios de versión
- Mergear a main

## 4. Detalles de Implementación

### A. HomeViewModel
- Conservar `recentRecipes` tal como está (últimas 5 por updatedAt DESC).
- Añadir `todayPreparations: StateFlow<List<MenuMealWithPreparation>>` usando
  `MenuRepository.obtenerPreparacionesDelDia(today)`.
- `today` = epoch millis del inicio del día local (00:00:00.000), no el instante actual.
- Ordenar el resultado por el orden fijo: desayuno, almuerzo, merienda, cena, postre, bebida.
  Reutilizar FIXED_MEAL_ORDER; no inventar otro orden.
- Añadir `togglePreparation(menuMealId: Long, confirmed: Boolean)` →
  `MenuRepository.confirmarPreparacion`.
- Si varios menús cubren hoy: incluir todas las comidas, sin duplicar por menuMealId.

### B. HomeScreen
- Conservar TopAppBar "ARPCshop".
- Nueva sección "Preparaciones de hoy", ANTES de "Recetas recientes":
    - Si hay preparaciones: por cada una mostrar tipo de comida, nombre de receta
      (o "Sin receta asignada"), Checkbox de confirmación conectado a togglePreparation,
      e indicador CheckCircle verde / RadioButtonUnchecked gris.
    - Al tocar el nombre de la receta → navegar a recipe_detail/{recipeId}.
    - Si no hay: tarjeta con "No hay preparaciones planificadas para hoy." y botón
      "Ir al planificador" → menu_list.
- Conservar la sección "Recetas recientes" y sus tarjetas.
- Añadir acceso visible a "Planificador" → menu_list.
- **Corregir mojibake**: reemplazar `AÃºn` por `Aún` y `Â¡` por `¡` en los textos.
  Revisar el archivo completo por otros caracteres mal codificados.

### C. Verificación del filtro de día (obligatoria)
Leer la query real de MenuMealDao que usa obtenerPreparacionesDelDia.
Reportar en report.md sección 2 la query literal y si compara correctamente
el día local con un Long epoch-millis. Si usa date() de SQLite sobre millis,
es incorrecto: aplicar el permiso condicional 3.2.

## 5. Entregables
- [ ] HomeViewModel y HomeScreen actualizados
- [ ] NavGraph con acceso a menu_list
- [ ] HomeViewModelTest ampliado con al menos 4 casos nuevos:
    - todayPreparaciones expone las comidas del día
    - el orden respeta FIXED_MEAL_ORDER
    - togglePreparation invoca el repositorio con el flag correcto
    - lista vacía cuando no hay menú que cubra hoy
- [ ] Test adicional con timestamps reales si se aplicó 3.2
- [ ] report.md + diff.patch + logs/ completos

## 6. Criterios de aceptación
- [ ] AC-9: HomeScreen muestra las preparaciones del día actual
- [ ] AC-10: indicador visual distingue preparado de pendiente
- [ ] AC-15: resumen de lo que hay que preparar hoy visible al abrir la app
- [ ] AC-Nav: acceso a menu_list y a recipe_detail funcionando
- [ ] AC-Mojibake: no quedan caracteres mal codificados en HomeScreen
- [ ] AC-Build: assembleDebug compila
- [ ] AC-Test: testDebugUnitTest pasa con ≥46 tests (42 previos + ≥4 nuevos)
- [ ] AC-Scope: git diff main...HEAD --name-only contiene SOLO archivos de 3.1/3.2

## 7. Verificación obligatoria
    git diff main...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase (pegar salida literal en report.md):
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 8. Entrega y formato de artefactos (REGLAS DURAS)

Depositar en `agents/gemini/executions/C-GEM-0012-home-preparaciones/`

PROHIBIDO usar `>` de PowerShell. Genera UTF-16LE y corrompe artefactos.

    git diff main...HEAD --output=agents/gemini/executions/C-GEM-0012-home-preparaciones/diff.patch

    gradlew :app:assembleDebug --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0012-home-preparaciones\logs\assembleDebug.log -Encoding utf8

    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0012-home-preparaciones\logs\testDebugUnitTest.log -Encoding utf8

report.md debe incluir:
- Hashes FRESCOS de `git log --oneline main..HEAD` (no copiados de entregas previas)
- La query literal del filtro de día y su veredicto
- Logs completos, no resúmenes
- Sección 5 con desviaciones reales verificadas contra el diff

## 9. Reglas de ejecución
1. No salir del alcance. Nada de refactors oportunistas.
2. Bloqueo → report.md (Bloqueos) y DETENERSE.
3. Ambigüedad → preguntar en report.md. Prohibido inventar en silencio.
4. Commits en feat/spec-002-home. NO tocar main.
5. No crear ni editar review.md ni agents/STATUS.md.