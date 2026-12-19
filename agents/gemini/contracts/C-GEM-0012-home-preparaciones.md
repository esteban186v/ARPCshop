# Contrato C-GEM-0012 — Preparaciones del día en HomeScreen

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Tareas | T-003 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-19 |
| Rama de trabajo | feat/spec-002-home |

## 1. Objetivo
Actualizar `HomeViewModel` y `HomeScreen` para cargar y mostrar las preparaciones de comidas programadas para el día actual desde `MenuRepository`, permitiendo confirmar/desmarcar su preparación, además de mantener la sección de recetas recientes.

## 2. Contexto mínimo obligatorio
- `specs/SPEC-002-planificador/design.md`
- `app/src/main/java/com/arpc/shop/features/home/HomeViewModel.kt`
- `app/src/main/java/com/arpc/shop/features/home/HomeScreen.kt`
- `app/src/main/java/com/arpc/shop/core/repository/MenuRepository.kt`

## 3. Alcance
### 3.1 Permitido
- `app/src/main/java/com/arpc/shop/features/home/HomeViewModel.kt`
- `app/src/main/java/com/arpc/shop/features/home/HomeScreen.kt`
- `app/src/main/java/com/arpc/shop/core/di/RecetarioModule.kt` (o actualización de inyección de HomeViewModel)
- `app/src/test/java/com/arpc/shop/features/home/HomeViewModelTest.kt`

### 3.2 Prohibido
- Modificar esquemas de Base de Datos o entidades Room.
- Alterar repositorios existentes fuera de corrección de bugs de UI.
- Cambiar librerías ni versiones en build.gradle.kts / libs.versions.toml.

## 4. Detalles de Implementación

### A. HomeViewModel
- Recibir `MenuRepository` además de `RecipeRepository`.
- Exponer `todayPreparations: StateFlow<List<MenuMealWithPreparation>>` consultando `menuRepository.obtenerPreparacionesDelDia(today)`.
- Proveer método `togglePreparation(menuMealId: Long, confirmed: Boolean)` para alternar la preparación usando `menuRepository.confirmarPreparacion`.

### B. HomeScreen
- Agregar la sección "Preparaciones de hoy".
- Mostrar la lista de comidas del día (`MenuMealWithPreparation`), con su tipo de comida (`mealType`), nombre de la receta asignada (o "Sin receta asignada" si es null) y un indicador/checkbox para confirmar o desmarcar la preparación.
- Si no hay preparaciones para el día, mostrar un mensaje informativo ("No hay preparaciones programadas para hoy").

### C. Inyección Koin
- Actualizar la definición de `HomeViewModel` en el módulo Koin para inyectar `MenuRepository`.

### D. Unit Tests
- Actualizar `HomeViewModelTest` con fakes de `MenuRepository` para verificar que `todayPreparations` emita las preparaciones del día y que `togglePreparation` invoque la confirmación correctamente.

## 5. Entregables
- [ ] Modificaciones en `HomeViewModel.kt`, `HomeScreen.kt`, `RecetarioModule.kt`, y `HomeViewModelTest.kt`.
- [ ] `report.md` + `diff.patch` + `logs/` en `agents/gemini/executions/C-GEM-0012-home-preparaciones/`.

## 6. Criterios de Aceptación
- [ ] AC-HomePrep: `HomeViewModel` expone `todayPreparations` correctamente.
- [ ] AC-UIPrep: `HomeScreen` muestra la sección de preparaciones del día y permite marcar/desmarcar confirmación.
- [ ] AC-Test: `gradlew :app:testDebugUnitTest` pasa exitosamente.
- [ ] AC-Build: `gradlew :app:assembleDebug` compila exitosamente.
