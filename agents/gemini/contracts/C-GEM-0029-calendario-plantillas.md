# Contrato C-GEM-0029 — Calendario y aplicación cíclica de plantillas

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Requisitos | R-9, R-10, R-11 |
| Agente | Gemini |
| Rama | feat/spec-002-calendario |
| Decisión cerrada | D-T: aplicación CÍCLICA |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el merge de feat/spec-006-precios. Si no: DETENERSE.
git checkout -b feat/spec-002-calendario

## 1. Objetivo
Elegir días en un calendario, seleccionar una plantilla de menú, y aplicarla
de forma cíclica hasta el último día seleccionado.

## 2. Contexto obligatorio
- core/repository/MenuTemplateRepository.kt
- core/repository/MenuRepository.kt
- core/database/Menu.kt, MenuDay.kt, MenuMeal.kt
- features/planificador/MenuFormViewModel.kt y MenuFormScreen.kt
- features/planificador/template/TemplateListScreen.kt y TemplateListViewModel.kt
- features/home/HomeViewModel.kt (ver cómo normaliza a medianoche local)
- navigation/NavGraph.kt

## 3. Alcance
### 3.1 Permitido
- features/planificador/template/CalendarDayPicker.kt (nuevo)
- features/planificador/template/TemplateApplication.kt (nuevo, función pura)
- features/planificador/MenuFormViewModel.kt
- features/planificador/MenuFormScreen.kt
- features/planificador/template/TemplateListScreen.kt (solo el acceso al formulario)
- navigation/NavGraph.kt (solo ruta/argumento templateId)
- core/di/PlanificadorModule.kt (solo bindings)
- app/src/test/.../planificador/template/TemplateApplicationTest.kt (nuevo)
- app/src/test/.../planificador/MenuFormViewModelTest.kt (solo añadir casos)

### 3.2 Prohibido
- features/compras/** (aprobado en 0026-0028)
- features/recetario/**, features/home/**
- Entidades, DAOs, repositorios, AppDatabase
- MenuDetailScreen/ViewModel, RecipePickerDialog
- agents/STATUS.md, review.md
- Nuevas dependencias. El calendario se hace con Compose ya disponible.
- Mergear a main

## 4. Implementación

### A. TemplateApplication.kt — función pura OBLIGATORIA
    internal fun mapTemplateDaysToDates(
        templateDayCount: Int,
        selectedDates: List<Long>
    ): List<Pair<Long, Int>>
Contrato:
- Ordena selectedDates ascendente y elimina duplicados.
- Índice de día de plantilla = posición % templateDayCount.
- templateDayCount <= 0 o selectedDates vacío → lista vacía.
- Ejemplo: templateDayCount=3 con 7 fechas → índices 0,1,2,0,1,2,0
  Los tests DEBEN invocarla directamente. Prohibido reimplementar la lógica en el test.

### B. CalendarDayPicker.kt
- Rejilla mensual con LazyVerticalGrid de 7 columnas.
- Navegación mes anterior / siguiente.
- Selección múltiple por toque. El día más lejano tocado define el fin del rango.
- Resaltar: seleccionados, hoy, días fuera del mes.
- Emitir Long epoch-millis a medianoche local, normalizando con Calendar
  (HOUR_OF_DAY, MINUTE, SECOND, MILLISECOND = 0), igual que HomeViewModel.

### C. MenuFormViewModel — modo plantilla
- Estado nuevo: selectedDates: List<Long>, templateId: Long?, templateDayCount: Int.
- Al aplicar: usar mapTemplateDaysToDates y crear MenuDay + MenuMeal por fecha,
  copiando las comidas del día de plantilla correspondiente.
- Validación: nombre obligatorio, al menos una fecha, plantilla con ≥1 día.
- Reutilizar la validación existente, no duplicarla ni alterarla.
- Si alguna fecha ya pertenece a otro menú: advertir antes de guardar.
  PROHIBIDO sobrescribir en silencio.

### D. MenuFormScreen
- Integrar CalendarDayPicker.
- Selector de plantilla si se entra sin templateId.
- Botón "Aplicar plantilla".
- Resumen visible: "N días · plantilla de M días · se repite K veces".
- Cuando viene de plantilla: "Creando desde plantilla: {nombre}".
- No alterar los campos ni la validación visual existente.

### E. Verificación a reportar
Comprobar si MenuTemplateRepository valida que las recetas aún existen al crear
desde plantilla. Reportar el comportamiento real. Si no valida y una receta fue
eliminada: advertir en MenuFormScreen antes de guardar. NO modificar el repositorio.

## 5. Criterios de aceptación (por CASO)
- [ ] AC-1: existe un test que verifica 3 días de plantilla sobre 7 fechas → 0,1,2,0,1,2,0
- [ ] AC-2: existe un test con fechas desordenadas y duplicadas → ordenadas y sin duplicados
- [ ] AC-3: existe un test con templateDayCount = 0 → lista vacía
- [ ] AC-4: existe un test con selectedDates vacío → lista vacía
- [ ] AC-5: existe un test con una sola fecha → [(fecha, 0)]
- [ ] AC-6: existe un test de ViewModel que verifica que aplicar plantilla crea
  MenuDay para cada fecha seleccionada con las comidas del día cíclico
- [ ] AC-7: existe un test que verifica que una fecha ya ocupada produce advertencia
- [ ] AC-8: el calendario permite seleccionar y deseleccionar días
- [ ] AC-9: el resumen "N días · plantilla de M · se repite K veces" es correcto
- [ ] AC-10: las fechas se emiten a medianoche local
- [ ] AC-11: assembleDebug compila
- [ ] AC-12: testDebugUnitTest pasa sin reducir el conteo previo (91)
- [ ] AC-13: no se añadió ninguna dependencia

## 6. Verificación obligatoria
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase, pegar la salida literal COMPLETA en el chat:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 7. Entrega
En agents/gemini/executions/C-GEM-0029-calendario-plantillas/
- report.md: qué se hizo, decisiones, desviaciones, bloqueos.
  SIN hashes, SIN lista de archivos, SIN changed-files.txt, SIN diff.patch.
- logs/assembleDebug.log y logs/testDebugUnitTest.log con Out-File -Encoding utf8
  PROHIBIDO `>` de PowerShell.
  Push de la rama al terminar.

## 8. Reglas
1. No salir del alcance.
2. Bloqueo → report.md y DETENERSE. No afirmar resultados no ejecutados.
3. Commits en feat/spec-002-calendario. NO tocar main.