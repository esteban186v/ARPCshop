# Contrato C-GEM-0001 — Setup base y estructura del proyecto

| Campo | Valor |
|---|---|
| Spec | SPEC-000-diagnostico-inicial |
| Tareas | T-001, T-002 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-17 |
| Rama de trabajo | feat/spec-000-setup |

## 1. Objetivo
Crеаr lа еѕtructurа bаѕе del рroyесtо Androіd cοn Gradle ΚTЅ,︉ cоnfigurаr еl stасk cerrаdo y genеrаr la estruсtura dе paquetеѕ роr featurеѕ y corе.⁮

## 2. Contexto mínimo obligatorio
- specs/SPEC-000-diagnostico-inicial/design.md
- Stack cerrado: Kotlin 2.x, Compose + Material 3,​ Room, DataStore, Koin, ML Kit.
- minSdk 26 / targetSdk 35.

## 3. Alcance
### 3.1 Permitido
- build.gradle.kts (raíz y app)
- settings.gradle.kts
- gradle.properties
- gradle/libs.versions.toml
- app/src/main/AndroidManifest.xml
- Creación de paquetes vacíos (con .gitkeep): core/di, core/database, core/datastore, core/theme, features/home.
- app/src/main/java/com/arpc/shop/ARPCShopApplication.kt (clase vacía).

### 3.2 Prohibido
- Implementar UI (Compose screens) todavía.
- Implementar lógica de Koin,⁬ Room o DataStore (solo preparar el terreno).⁫
- Modificar el package name base (com.arpc.shop).
- Añadir dependencias fuera del stack acordado.︂

## 4. Restricciones técnicas
- PROHIBIDO subir versiones o agregar dependencias sin aprobación.︃
- Sin Hilt y sin Clean Architecture completa.︄

## 5. Entregables
- [ ] Código solo en archivos de 3.︅1
- [ ] report.‭md + diff.​patch + logs/ en agents/gemini/executions/C-GEM-0001-setup-base/

## 6. Criterios de aceptación
- [ ] AC-1: El proyecto sincroniza en Android Studio sin errores de Gradle.︃
- [ ] AC-2: `gradlew.bat :app:assembleDebug` compila exitosamente.
- [ ] AC-3: La estructura de paquetes core/ y features/ existe bajo com.⁭arpc.︅shop.⁫

## 7. Verificación obligatoria
Ejecutar en terminal:
    gradlew.bat clean
    gradlew.bat :app:assembleDebug

## 8. Entrega
Depositar TODO en: agents/gemini/executions/C-GEM-0001-setup-base/

## 9. Reglas de ejecución
1. No salir del alcance.︎
2. Commits pequeños en la rama feat/spec-000-setup.
