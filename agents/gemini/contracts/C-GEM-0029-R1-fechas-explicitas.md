# Contrato C-GEM-0029-R1 — Honrar las fechas explícitas y el ciclo real

| Campo | Valor |
|---|---|
| Padre | C-GEM-0029 (APROBADO_CON_OBS) |
| Requisito | R-11 |
| Rama | feat/spec-002-calendario (la misma) |

## 1. Objetivo
Que aplicar una plantilla cree un MenuDay exactamente por cada fecha seleccionada,
con las comidas del día de plantilla que indica mapTemplateDaysToDates.

## 2. Alcance
### 2.1 Permitido
- core/repository/MenuTemplateRepository.kt
  → SOLO AÑADIR un método nuevo. PROHIBIDO modificar crearMenuDesdePlantilla
  existente o guardarComoPlantilla.
- features/planificador/MenuFormViewModel.kt
- app/src/test/.../planificador/MenuFormViewModelTest.kt (solo añadir casos)
- core/di/*Module.kt si hace falta algún binding

### 2.2 Prohibido
- Modificar la firma o el cuerpo de crearMenuDesdePlantilla existente
- Entidades, DAOs, AppDatabase
- features/compras/**, features/recetario/**, features/home/**
- CalendarDayPicker.kt, TemplateApplication.kt (ya aprobados)
- Nuevas dependencias. Mergear a main.

## 3. Implementación

### A. Método nuevo en MenuTemplateRepository
    suspend fun crearMenuDesdePlantillaEnFechas(
        templateId: Long,
        dateToTemplateDayIndex: List<Pair<Long, Int>>,
        newName: String
    ): Long
Comportamiento:
- Crear el Menu con startDate = mínima fecha, endDate = máxima fecha, isTemplate = false.
- Ordenar los días de la plantilla por (date, id) para tener un orden estable.
- Por cada par (fecha, índice): crear un MenuDay con esa fecha exacta y su dayOfWeek,
  y copiar las MenuMeal del día de plantilla en la posición `índice`.
- Si el índice excede el número de días de plantilla, usar módulo.
- Si la plantilla no tiene comidas, crear las comidas por defecto con recipeId null.
- Todo en una transacción.
- Devolver 0L si la plantilla no existe.
- PROHIBIDO crear días que no estén en la lista recibida.

### B. MenuFormViewModel
Cuando selectedDates no esté vacío, pasar el resultado COMPLETO de
mapTemplateDaysToDates al método nuevo. No reducirlo a min/max.
Cuando selectedDates esté vacío, mantener el camino actual con rango y días de semana.

### C. Tests obligatorios (invocando producción)
- Un test que aplique una plantilla de 3 días sobre 4 fechas explícitas NO contiguas
  y verifique que se crean exactamente 4 MenuDay, con esas fechas, y que el orden
  de comidas corresponde a los índices 0,1,2,0.
- Un test que verifique que NO se crean días intermedios no seleccionados.
- Un test que verifique que el camino sin fechas explícitas sigue usando
  crearMenuDesdePlantilla (sin regresión).
  Usar fakes que registren las fechas realmente creadas, no solo start/end.

## 4. Criterios de aceptación (por CASO)
- [ ] AC-1: existe un test que verifica 4 MenuDay para 4 fechas no contiguas
- [ ] AC-2: existe un test que verifica el orden cíclico 0,1,2,0 en las comidas creadas
- [ ] AC-3: existe un test que verifica que no se crean días no seleccionados
- [ ] AC-4: existe un test que verifica que sin fechas explícitas se usa el método antiguo
- [ ] AC-5: los tests inspeccionan las fechas creadas, no solo el rango
- [ ] AC-6: crearMenuDesdePlantilla existente no cambió
- [ ] AC-7: assembleDebug compila
- [ ] AC-8: testDebugUnitTest pasa sin reducir el conteo previo (98)

## 5. Verificación
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain
Conteo por clase, salida literal COMPLETA pegada en el chat.

## 6. Entrega
En agents/gemini/executions/C-GEM-0029-calendario-plantillas/
- report.md con sección R1: qué se hizo, decisiones, desviaciones, bloqueos.
  SIN hashes, SIN lista de archivos, SIN diff.patch.
- logs/ completos con Out-File -Encoding utf8
  Push de la rama al terminar.