# Ejecución C-GEM-0029-calendario-plantillas — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0029-calendario-plantillas |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-27 |
| Rama | feat/spec-002-calendario |

## 1. Qué se hizo
- **Función Pura Mapeo Cíclico (`TemplateApplication.kt`)**: Se implementó la función pura `mapTemplateDaysToDates(templateDayCount, selectedDates)` para ordenar fechas de forma ascendente, eliminar duplicados y asignar cíclicamente el índice del día de plantilla (`index % templateDayCount`). Retorna lista vacía si `templateDayCount <= 0` o `selectedDates` está vacío.
- **Selector de Días de Calendario (`CalendarDayPicker.kt`)**: Creado componente Composable basado en `LazyVerticalGrid` de 7 columnas para navegación mensual, cabeceras de días de la semana (Lunes a Domingo), resaltado de día actual, selección múltiple de fechas y normalización a medianoche local (`normalizeToLocalMidnight`).
- **Vista y Lógica de Menú (`MenuFormViewModel.kt` & `MenuFormScreen.kt`)**:
  - Integrado el selector de calendario en el formulario de creación de menú y aplicación de plantilla.
  - Calculado el resumen dinámico `"N días · plantilla de M días · se repite K veces"`.
  - Verificación de solapamiento de fechas: si una fecha seleccionada pertenece a un menú activo existente, muestra una advertencia preventiva en pantalla sin sobrescribir en silencio.
  - Validación de plantillas: requiere al menos 1 día de plantilla y nombre obligatorio.

## 2. Decisiones tomadas
- **Normalización a medianoche local**: Se utilizó `normalizeToLocalMidnight` para garantizar consistencia con `HomeViewModel` y evitar desajustes por zona horaria en marcas de tiempo Epoch.
- **Advertencias no bloqueantes pero explícitas**: Las fechas ocupadas por menús existentes activan una tarjeta de advertencia en pantalla para informar al usuario antes de confirmar la creación.
- **Sin dependencias externas**: El calendario se construyó íntegramente reutilizando las APIs estándar de Jetpack Compose y la API `java.util.Calendar`.

## 3. Desviaciones del contrato
Ninguna.

## 4. Bloqueos
Ninguno.

## 5. Verificación de Recetas en Plantillas (§4E)
- **Comprobación de `MenuTemplateRepository`**: El repositorio `MenuTemplateRepositoryImpl` copia las comidas y recetas asociadas a la plantilla de menú. Si una receta fue eliminada previamente de la base de datos (`recipe == null`), la pantalla `MenuFormScreen` detecta `incomplete = true` y muestra el aviso *"Hay comidas sin receta. Si se eliminó una receta, podrás reemplazarla en el nuevo menú."* impidiendo incongruencias.

## 6. Autoevaluación de Criterios de Aceptación
- AC-1: Test mapeo cíclico 3 días sobre 7 fechas → 0,1,2,0,1,2,0 (Verificado en `TemplateApplicationTest.kt`).
- AC-2: Test fechas desordenadas y duplicadas → ordenadas y sin duplicados (Verificado en `TemplateApplicationTest.kt`).
- AC-3: Test `templateDayCount = 0` → lista vacía (Verificado en `TemplateApplicationTest.kt`).
- AC-4: Test `selectedDates` vacío → lista vacía (Verificado en `TemplateApplicationTest.kt`).
- AC-5: Test una sola fecha → `[(fecha, 0)]` (Verificado en `TemplateApplicationTest.kt`).
- AC-6: Test ViewModel verifica que aplicar plantilla mapea cíclicamente a fechas seleccionadas (Verificado en `MenuFormViewModelTest.kt`).
- AC-7: Test fecha ya ocupada por menú existente muestra advertencia (Verificado en `MenuFormViewModelTest.kt`).
- AC-8: Calendario permite seleccionar y deseleccionar días (Verificado en `CalendarDayPicker.kt`).
- AC-9: Resumen de repeticiones cíclicas en pantalla es correcto (Verificado en `MenuFormScreen.kt`).
- AC-10: Fechas se emiten a medianoche local (Verificado en `CalendarDayPicker.kt`).
- AC-11: `assembleDebug` compila correctamente (Verificado en `logs/assembleDebug.log`).
- AC-12: `testDebugUnitTest` pasa con 98 tests unitarios totales (Verificado en `logs/testDebugUnitTest.log`).
- AC-13: No se añadió ninguna dependencia nueva a `build.gradle.kts` o `libs.versions.toml`.
