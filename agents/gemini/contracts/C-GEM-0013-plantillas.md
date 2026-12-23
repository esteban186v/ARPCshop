# Contrato C-GEM-0013 (ENMIENDA A) — Plantillas + calendario + aplicación al rango

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Tareas | T-009, T-010, T-012 (nueva), T-013 (nueva) |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO — sustituye la versión anterior sin ejecutar |
| Emitido | 2026-12-20 |
| Rama de trabajo | feat/spec-002-plantillas |
| Depende de | C-GEM-0009 ✅ · 0010+R1 ✅ · 0011+R1 ✅ · 0012 ✅ |

## 0. Precondición de rama (obligatoria)

    git checkout main
    git log --oneline -3
    git branch --show-current

El commit 614dd66 DEBE aparecer en main. Si no: DETENERSE y reportar en Bloqueos.
Pegar salida FRESCA en report.md. Prohibido copiar hashes de entregas previas.

    git checkout -b feat/spec-002-plantillas

## 1. Objetivo

Guardar menús como plantilla, listarlas, y crear menús nuevos seleccionando días
en un calendario y aplicando la plantilla elegida de forma cíclica hasta el último
día seleccionado.

## 2. Contexto mínimo obligatorio

- `specs/SPEC-002-planificador/requirements.md` → AC-11, AC-12, AC-13
- Requisitos nuevos: R-9 (calendario), R-10 (aplicar plantilla), R-11 (rango cíclico)
- `core/repository/MenuTemplateRepository.kt`
- `core/repository/MenuRepository.kt`
- `core/database/Menu.kt`, `MenuDay.kt`, `MenuMeal.kt`
- `features/planificador/MenuFormViewModel.kt` y `MenuFormScreen.kt`
- `features/planificador/detail/MenuDetailScreen.kt` y `MenuDetailViewModel.kt`
- `navigation/NavGraph.kt`

## 3. Alcance

### 3.1 Permitido (crear)
- `features/planificador/template/TemplateListViewModel.kt`
- `features/planificador/template/TemplateListScreen.kt`
- `features/planificador/template/SaveAsTemplateDialog.kt`
- `features/planificador/template/CalendarDayPicker.kt`
- `features/planificador/template/TemplateApplication.kt`  ← función pura, ver §4A
- `app/src/test/java/com/arpc/shop/features/planificador/template/TemplateListViewModelTest.kt`
- `app/src/test/java/com/arpc/shop/features/planificador/template/TemplateApplicationTest.kt`

### 3.2 Permitido (modificar, límite estricto)
- `detail/MenuDetailScreen.kt` → SOLO acción "Guardar como plantilla" + diálogo
- `detail/MenuDetailViewModel.kt` → SOLO añadir saveAsTemplate(name).
  PROHIBIDO tocar uiState, allRecipes, assignRecipe, clearRecipe,
  confirmPreparation, FIXED_MEAL_ORDER
- `MenuFormViewModel.kt` → SOLO modo plantilla + fechas seleccionadas + aplicar.
  PROHIBIDO alterar la validación de fechas existente
- `MenuFormScreen.kt` → SOLO añadir calendario, selector de plantilla e indicador de origen
- `navigation/NavGraph.kt` → SOLO template_list y argumento templateId en menu_form
- `core/di/PlanificadorModule.kt` → SOLO registrar ViewModels nuevos
- `app/src/test/.../MenuFormViewModelTest.kt` → SOLO añadir casos. No modificar los 4 existentes

### 3.3 Prohibido
- `features/home/**`, `features/recetario/**`
- Entidades, DAOs, repositorios
- `agents/STATUS.md` y cualquier `review.md`
- Nuevas dependencias (el calendario se construye con Compose ya disponible)
- Mergear a main

## 4. Detalles de Implementación

### A. TemplateApplication.kt — función pura OBLIGATORIA

La lógica cíclica debe ser una función pura testeable, NO lógica dentro del composable:

    internal fun mapTemplateDaysToDates(
        templateDayCount: Int,
        selectedDates: List<Long>
    ): List<Pair<Long, Int>>

Contrato de la función:
- Ordena selectedDates ascendente y elimina duplicados.
- Asigna a cada fecha el índice de día de plantilla = posición % templateDayCount.
- Si templateDayCount <= 0 o selectedDates vacío → devuelve lista vacía.
- Ejemplo: templateDayCount=3, 7 fechas → índices 0,1,2,0,1,2,0

Los tests DEBEN invocar esta función directamente. Prohibido reimplementar
la lógica dentro del test (eso invalida la cobertura).

### B. CalendarDayPicker.kt
- Rejilla mensual con LazyVerticalGrid (7 columnas), navegación mes anterior/siguiente.
- Selección múltiple de días por toque; el día tocado más lejano define el fin del rango.
- Resaltar visualmente: días seleccionados, día de hoy, días fuera del mes actual.
- Emitir la lista de fechas seleccionadas como Long epoch-millis a medianoche local.
- Normalizar con Calendar (HOUR_OF_DAY/MINUTE/SECOND/MILLISECOND = 0), igual que HomeViewModel.

### C. MenuFormViewModel — modo plantilla
- Nuevo modo con templateId: Long.
- Estado adicional: selectedDates: List<Long>, templateDayCount: Int.
- Al aplicar: usar mapTemplateDaysToDates y crear MenuDay + MenuMeal por cada fecha,
  copiando las comidas del día de plantilla correspondiente.
- Validación: nombre obligatorio, al menos 1 fecha, plantilla con ≥1 día.
- Reutilizar la validación de fechas existente, no duplicarla.
- Si alguna fecha seleccionada ya pertenece a otro menú: advertir antes de guardar,
  no sobrescribir en silencio.

### D. MenuFormScreen
- Cuando viene de plantilla: mostrar "Creando desde plantilla: {nombre}".
- Integrar CalendarDayPicker para elegir días.
- Selector de plantilla (si se entra sin templateId).
- Botón "Aplicar plantilla" y resumen: "N días · plantilla de M días · se repite K veces".
- No alterar campos ni validación visual existente.

### E. SaveAsTemplateDialog + acción en detalle
- Campo nombre precargado con "{nombre del menú} (plantilla)".
- Validación: nombre no vacío.
- MenuDetailViewModel.saveAsTemplate(name) → MenuTemplateRepository.guardarComoPlantilla.
- Snackbar "Plantilla guardada".

### F. TemplateListViewModel / TemplateListScreen
- StateFlow<List<Menu>> desde listarPlantillas(), solo isTemplate = true.
- Tarjetas con nombre y nº de días/comidas configuradas.
- Toque → menu_form?templateId={id}.
- Eliminar con confirmación → MenuRepository.eliminarMenu.
- Estado vacío: "No tienes plantillas. Guarda un menú como plantilla desde su detalle."

### G. Riesgo del design a cubrir
Verificar si MenuTemplateRepository valida que las recetas aún existen al crear
desde plantilla. Reportar el comportamiento real en report.md §2.
Si NO valida y una receta fue eliminada: advertir en MenuFormScreen antes de guardar.
NO modificar el repositorio.

## 5. Entregables
- [ ] 5 archivos nuevos de producción + 2 de test
- [ ] Modificaciones acotadas según §3.2
- [ ] TemplateApplicationTest con ≥4 casos:
  - 3 días de plantilla sobre 7 fechas → 0,1,2,0,1,2,0
  - fechas desordenadas y duplicadas → ordenadas y sin duplicados
  - templateDayCount = 0 → lista vacía
  - selectedDates vacío → lista vacía
- [ ] TemplateListViewModelTest con ≥3 casos (solo plantillas, eliminar, vacío)
- [ ] MenuFormViewModelTest ampliado con ≥2 casos del modo plantilla
- [ ] report.md + diff.patch + logs/ completos

## 6. Criterios de aceptación
- [ ] AC-11: guardar menú como plantilla con nombre descriptivo
- [ ] AC-12: crear menú desde plantilla copia comidas ajustando fechas
- [ ] AC-13: lista de plantillas navegable
- [ ] AC-R9: selección de días desde calendario funciona
- [ ] AC-R10: se aplica la plantilla elegida a los