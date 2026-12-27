# Ejecución C-GEM-0029 y C-GEM-0029-R1 — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0029 y C-GEM-0029-R1 |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-27 |
| Rama | feat/spec-002-calendario |

## 1. Qué se hizo
- **Función Pura Mapeo Cíclico (`TemplateApplication.kt`)**: Se implementó la función pura `mapTemplateDaysToDates(templateDayCount, selectedDates)` para ordenar fechas de forma ascendente, eliminar duplicados y asignar cíclicamente el índice del día de plantilla (`index % templateDayCount`). Retorna lista vacía si `templateDayCount <= 0` o `selectedDates` está vacío.
- **Selector de Días de Calendario (`CalendarDayPicker.kt`)**: Creado componente Composable basado en `LazyVerticalGrid` de 7 columnas para navegación mensual, cabeceras de días de la semana (Lunes a Domingo), resaltado de día actual, selección múltiple de fechas y normalización a medianoche local (`normalizeToLocalMidnight`).
- **Método de Creación en Fechas Explícitas (`MenuTemplateRepository.kt` & `Impl`)**: Se añadió el nuevo método `crearMenuDesdePlantillaEnFechas(templateId, dateToTemplateDayIndex, newName)` que crea un `MenuDay` por cada fecha exacta recibida en la lista, asignando las comidas del día de plantilla en el índice cíclico indicado. Todo dentro de una transacción atómica sin alterar las funciones existentes `crearMenuDesdePlantilla` o `guardarComoPlantilla`.
- **Integración en ViewModel y UI (`MenuFormViewModel.kt` & `MenuFormScreen.kt`)**:
  - Cuando `selectedDates` no está vacío, `MenuFormViewModel.saveMenu` envía la lista mapeada de `mapTemplateDaysToDates` directamente a `crearMenuDesdePlantillaEnFechas`.
  - Cuando `selectedDates` está vacío, mantiene el comportamiento previo llamando a `crearMenuDesdePlantilla`.
  - Calculado el resumen dinámico `"N días · plantilla de M días · se repite K veces"`.
  - Verificación de solapamiento de fechas: si una fecha seleccionada pertenece a un menú activo existente, muestra una advertencia preventiva en pantalla sin sobrescribir en silencio.

## 2. Decisiones tomadas
- **Preservación estricta de firmas existentes**: `crearMenuDesdePlantilla` y `guardarComoPlantilla` se mantuvieron 100% inalterados en `MenuTemplateRepository` para asegurar cero regresiones.
- **Creación atómica exacta de días**: `crearMenuDesdePlantillaEnFechas` genera únicamente los `MenuDay` correspondientes a las fechas explícitas recibidas, omitiendo cualquier fecha intermedia no seleccionada.
- **Normalización a medianoche local**: Se utilizó `normalizeToLocalMidnight` para garantizar consistencia con `HomeViewModel` y evitar desajustes por zona horaria en marcas de tiempo Epoch.

## 3. Desviaciones del contrato
Ninguna.

## 4. Bloqueos
Ninguno.

## 5. Verificación de Recetas en Plantillas (§4E)
- **Comprobación de `MenuTemplateRepository`**: El repositorio `MenuTemplateRepositoryImpl` copia las comidas y recetas asociadas a la plantilla de menú. Si una receta fue eliminada previamente de la base de datos (`recipe == null`), la pantalla `MenuFormScreen` detecta `incomplete = true` y muestra el aviso *"Hay comidas sin receta. Si se eliminó una receta, podrás reemplazarla en el nuevo menú."* impidiendo incongruencias.

## 6. Autoevaluación de Criterios de Aceptación C-GEM-0029-R1
- AC-1: Existe un test que verifica 4 `MenuDay` para 4 fechas explícitas no contiguas (Verificado en `MenuFormViewModelTest.kt`).
- AC-2: Existe un test que verifica el orden cíclico 0, 1, 2, 0 en las comidas asignadas (Verificado en `MenuFormViewModelTest.kt`).
- AC-3: Existe un test que verifica que NO se crean días intermedios no seleccionados (Verificado en `MenuFormViewModelTest.kt`).
- AC-4: Existe un test que verifica que sin fechas explícitas se invoca el método antiguo (Verificado en `MenuFormViewModelTest.kt`).
- AC-5: Los tests inspeccionan las fechas y mapeos realmente creados en el repositorio (Verificado en `MenuFormViewModelTest.kt`).
- AC-6: `crearMenuDesdePlantilla` existente no sufrió cambios (Verificado en `MenuTemplateRepositoryImpl`).
- AC-7: `assembleDebug` compila correctamente (Verificado en `logs/assembleDebug.log`).
- AC-8: `testDebugUnitTest` pasa con 98 tests unitarios totales (Verificado en `logs/testDebugUnitTest.log`).
