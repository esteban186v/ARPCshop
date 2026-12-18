# Contrato C-GEM-0003 — UI Inicial (Material 3 + HomeScreen)

| Campo | Valor |
|---|---|
| Spec | SPEC-000-diagnostico-inicial |
| Tareas | T-004 (UI Básica y Tema) |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-18 |
| Rama de trabajo | feat/spec-000-ui |

## 1. Objetivo
Implementar la capa de UI base con tema Material 3 personalizado y una pantalla de inicio funcional usando Jetpack Compose.

## 2. Contexto mínimo obligatorio
- `specs/SPEC-000-diagnostico-inicial/design.md`
- Stack: Compose + Material 3 (versiones en `libs.versions.toml`)
- Estructura: `features/home/`, `core/theme/`

## 3. Alcance
### 3.1 Permitido
- `app/src/main/java/com/arpc/shop/core/theme/` (Theme.kt, Color.kt, Type.kt)
- `app/src/main/java/com/arpc/shop/features/home/HomeScreen.kt`
- `app/src/main/java/com/arpc/shop/MainActivity.kt`
- `app/build.gradle.kts` (SOLO habilitar Compose features si faltan)

### 3.2 Prohibido
- Implementar navegación compleja todavía (solo setup básico).
- Implementar lógica de negocio o ViewModels (aún no hay features).
- Cambiar versiones de librerías.

## 4. Detalles de Implementación

### A. Tema Material 3 (`core/theme/`)
1. `Color.kt`: Definir paleta base (primarios, secundarios, tonos neutros).
   - Sugerencia: Verde/azul como base, personalizable después.
2. `Type.kt`: Definir Typography con fuentes del sistema por defecto.
3. `Theme.kt`: Crear `ARPCShopTheme` con:
   - Soporte para `darkTheme`
   - `dynamicColor` deshabilitado (para control total de colores)
   - Uso de `MaterialTheme` de Compose

### B. HomeScreen (`features/home/`)
1. Crear `HomeScreen` composable con:
   - `Scaffold` con `TopAppBar` (título: "ARPCshop")
   - Contenido central con texto "Bienvenido a ARPCshop"
   - Botón dummy "Explorar" (sin acción aún)
2. Debe usar `ARPCShopTheme` correctamente.

### C. MainActivity
1. Modificar `MainActivity` para:
   - Llamar a `setContent { ARPCShopTheme { HomeScreen() } }`
   - No usar `setContentView` (solo Compose)

## 5. Entregables
- [ ] Código fuente en `core/theme/`, `features/home/`, `MainActivity.kt`.
- [ ] La app debe compilarse y mostrar la pantalla de inicio.
- [ ] `report.md` + `diff.patch` + `logs/` en `agents/gemini/executions/C-GEM-0003-ui-inicial/`.

## 6. Criterios de aceptación
- [ ] AC-4: Al lanzar la app, se muestra `HomeScreen` con TopAppBar y contenido.
- [ ] AC-8: La app usa `ARPCShopTheme` con colores Material 3.
- [ ] AC-Build: `gradlew :app:assembleDebug` compila sin errores.
- [ ] AC-Run: La app se ejecuta en emulador sin crashes.

## 7. Verificación obligatoria
Ejecutar en la terminal de Android Studio:

    gradlew :app:assembleDebug

La salida completa debe guardarse en `logs/`.

## 8. Entrega
Depositar TODO en: `agents/gemini/executions/C-GEM-0003-ui-inicial/`
- `report.md` (usar `agents/_templates/execution_report.md`)
- `diff.patch`
- `logs/` (salida de cada comando de la sección 7)

## 9. Reglas de ejecución
1. No salir del alcance. Si algo bloquea: documentarlo en report.md (Bloqueos) y DETENERSE.
2. Ambigüedad -> pregunta en report.md; prohibido inventar requisitos en silencio.
3. Commits pequeños en la rama `feat/spec-000-ui`; no tocar main.
4. No agregar dependencias ni cambiar versiones sin aprobación.