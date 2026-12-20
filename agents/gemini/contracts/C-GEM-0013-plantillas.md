# Contrato C-GEM-0013 — Plantillas de menú reutilizables

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Tareas | T-009, T-010 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-20 |
| Rama de trabajo | feat/spec-002-plantillas |
| Depende de | C-GEM-0009 ✅ · 0010+R1 ✅ · 0011+R1 ✅ · 0012 ✅ |

## 0. Precondición de rama (obligatoria)

    git checkout main
    git log --oneline -3
    git branch --show-current

El commit 614dd66 DEBE aparecer en main. Si no: DETENERSE y reportar en Bloqueos.
Pegar la salida FRESCA en report.md. Prohibido copiar hashes de entregas previas.

    git checkout -b feat/spec-002-plantillas

## 1. Objetivo

Permitir guardar un menú existente como plantilla y crear menús nuevos a partir de
plantillas, ajustando el rango de fechas y los días de semana.

## 2. Contexto mínimo obligatorio

- `specs/SPEC-002-planificador/requirements.md` → AC-11, AC-12, AC-13
- `app/src/main/java/com/arpc/shop/core/repository/MenuTemplateRepository.kt`
- `app/src/main/java/com/arpc/shop/core/database/Menu.kt` (campo isTemplate)
- `app/src/main/java/com/arpc/shop/features/planificador/MenuFormViewModel.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/MenuFormScreen.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/detail/MenuDetailScreen.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/detail/MenuDetailViewModel.kt`
- `app/src/main/java/com/arpc/shop/navigation/NavGraph.kt`

## 3. Alcance

### 3.1 Permitido (crear)
- `app/src/main/java/com/arpc/shop/features/planificador/template/TemplateListViewModel.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/template/TemplateListScreen.kt`
- `app/src/main/java/com/arpc/shop/features/planificador/template/SaveAsTemplateDialog.kt`
- `app/src/test/java/com/arpc/shop/features/planificador/template/TemplateListViewModelTest.kt`

### 3.2 Permitido (modificar, con límite estricto)
- `features/planificador/detail/MenuDetailScreen.kt`
  → SOLO añadir la acción "Guardar como plantilla" y conectar el diálogo.
- `features/planificador/detail/MenuDetailViewModel.kt`
  → SOLO añadir saveAsTemplate(name). PROHIBIDO tocar uiState, allRecipes,
  assignRecipe, clearRecipe, confirmPreparation o FIXED_MEAL_ORDER.
- `features/planificador/MenuFormViewModel.kt`
  → SOLO añadir el modo "desde plantilla" (templateId) y su precarga.
  PROHIBIDO alterar la validación de fechas existente.
- `features/planificador/MenuFormScreen.kt`
  → SOLO mostrar el indicador de origen cuando viene de plantilla.
- `navigation/NavGraph.kt`
  → SOLO añadir template_list y el argumento templateId en menu_form.
- `core/di/PlanificadorModule.kt`
  → SOLO registrar los nuevos ViewModels.
- `app/src/test/java/com/arpc/shop/features/planificador/MenuFormViewModelTest.kt`
  → SOLO añadir casos del modo plantilla. No modificar los 4 existentes.

### 3.3 Prohibido
- `features/home/**` (aprobado en 0012)
- `features/recetario/**`
- Entidades, DAOs, repositorios (aprobados en 0009)
- `agents/STATUS.md` y cualquier `review.md`
- Nuevas dependencias o cambios de versión
- Mergear a main

## 4. Detalles de Implementación

### A. SaveAsTemplateDialog
- Campo de texto para el nombre de la plantilla, precargado con
  "{nombre del menú} (plantilla)".
- Validación: nombre no vacío.
- Al confirmar → MenuDetailViewModel.saveAsTemplate(name) →
  MenuTemplateRepository.guardarComoPlantilla(menuId, name).
- Feedback: Snackbar "Plantilla guardada".

### B. MenuDetailViewModel.saveAsTemplate
- Función nueva que delega en MenuTemplateRepository.
- No alterar ningún estado ni función existente.

### C. MenuDetailScreen
- Añadir acción "Guardar como plantilla" en el TopAppBar (menú de acciones o botón).
- Abrir SaveAsTemplateDialog.
- No modificar el resto de la pantalla.

### D. TemplateListViewModel
- StateFlow<List<Menu>> desde MenuTemplateRepository.listarPlantillas().
- Solo plantillas (isTemplate = true).
- Función deleteTemplate(menuId) → MenuRepository.eliminarMenu.

### E. TemplateListScreen
- LazyColumn de tarjetas con nombre de plantilla y número de comidas configuradas.
- Al tocar → navegar a menu_form?templateId={id}.
- Acción eliminar con diálogo de confirmación.
- Estado vacío: "No tienes plantillas. Guarda un menú como plantilla desde su detalle."
- Acceso desde MenuListScreen NO es parte de este contrato si requiere modificar
  MenuListScreen; en ese caso conectar la entrada desde NavGraph o reportar en Bloqueos.

### F. MenuFormViewModel — modo plantilla
- Nuevo modo con templateId: Long.
- Al abrir en ese modo: precargar la estructura de comidas de la plantilla.
- El usuario debe indicar igualmente nombre, fecha inicio, fecha fin y días.
- Al guardar → MenuTemplateRepository.crearMenuDesdePlantilla(
  templateId, newStartDate, newEndDate, selectedDaysOfWeek).
- Validación de fechas: reutilizar la existente, no duplicarla.

### G. MenuFormScreen
- Cuando viene de plantilla, mostrar encima del formulario:
  "Creando desde plantilla: {nombre}".
- No alterar los campos ni la validación visual existente.

### H. Riesgo del design a cubrir
El design advierte: "Plantillas con recetas eliminadas".
Verificar si MenuTemplateRepository ya valida que las recetas existen al crear
desde plantilla. Reportar en report.md sección 2 el comportamiento real.
Si NO valida y una receta fue eliminada: mostrar advertencia al usuario en
MenuFormScreen antes de guardar. NO modificar el repositorio.

## 5. Entregables
- [ ] 3 archivos nuevos de UI + 1 de test
- [ ] Modificaciones acotadas en detail/, MenuForm*, NavGraph, PlanificadorModule
- [ ] TemplateListViewModelTest con ≥3 casos:
    - listarPlantillas expone solo isTemplate = true
    - deleteTemplate invoca el repositorio con el id correcto
    - estado vacío cuando no hay plantillas
- [ ] MenuFormViewModelTest ampliado con ≥2 casos:
    - modo plantilla precarga la estructura de comidas
    - guardar en modo plantilla invoca crearMenuDesdePlantilla con fechas y días
- [ ] report.md + diff.patch + logs/ completos

## 6. Criterios de aceptación
- [ ] AC-11: guardar menú como plantilla la almacena con nombre descriptivo
- [ ] AC-12: crear menú desde plantilla copia la estructura ajustando fechas
- [ ] AC-13: lista de plantillas disponible y navegable
- [ ] AC-Del: eliminar plantilla con confirmación funciona
- [ ] AC-Reg: los 4 tests de MenuFormViewModelTest y los 5 de MenuDetailViewModelTest siguen pasando
- [ ] AC-Build: assembleDebug compila
- [ ] AC-Test: testDebugUnitTest pasa con ≥51 tests (46 + ≥5 nuevos)
- [ ] AC-Scope: git diff main...HEAD --name-only contiene SOLO archivos de 3.1/3.2

## 7. Verificación obligatoria
    git diff main...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase (pegar salida literal en report.md):
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 8. Entrega y formato de artefactos (REGLAS DURAS)

Depositar en `agents/gemini/executions/C-GEM-0013-plantillas/`

PROHIBIDO usar `>` de PowerShell.

    git diff main...HEAD --output=agents/gemini/executions/C-GEM-0013-plantillas/diff.patch

    gradlew :app:assembleDebug --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0013-plantillas\logs\assembleDebug.log -Encoding utf8

    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain 2>&1 | Out-File -FilePath agents\gemini\executions\C-GEM-0013-plantillas\logs\testDebugUnitTest.log -Encoding utf8

report.md DEBE incluir (la omisión de cualquiera es hallazgo):
- Hashes FRESCOS de git log --oneline main..HEAD
- Lista exacta de archivos creados/modificados
- Conteo de tests por clase, salida literal
- Salida literal de git diff main...HEAD --name-only
- Comportamiento real de validación de recetas eliminadas (§4H)
- Logs completos, no resúmenes

## 9. Reglas de ejecución
1. No salir del alcance. Los límites de 3.2 son estrictos.
2. Bloqueo → report.md (Bloqueos) y DETENERSE.
3. Ambigüedad → preguntar en report.md. Prohibido inventar en silencio.
4. Commits en feat/spec-002-plantillas. NO tocar main.
5. No crear ni editar review.md ni agents/STATUS.md.