# SPEC-000 — Estado Cero del Proyecto · Requirements

## 1. Problema / objetivo
Establecer una base de proyecto Android funcional y correctamente configurada que sirva como fundación para construir las features del Recetario + Planificador + Compras Inteligentes.

## 2. Contexto
- App personal, offline-first, costo 0.
- Stack cerrado: Kotlin 2.x, Compose + Material 3, Room + DataStore, Koin, MVVM simple, ML Kit.
- minSdk 26 / targetSdk 35.

## 3. Historias de usuario
- HU-1: Como desarrollador quiero un proyecto que compile sin errores para construir features.
- HU-2: Como desarrollador quiero Koin configurado para inyectar dependencias.
- HU-3: Como desarrollador quiero Room configurado para expandir el modelo.
- HU-4: Como desarrollador quiero DataStore para preferencias.
- HU-5: Como desarrollador quiero una pantalla inicial visible.
- HU-6: Como desarrollador quiero tema Material 3.

## 4. Criterios de aceptación (EARS)
- AC-1 (ubicuo): THE SYSTEM SHALL compilar con `gradlew :app:assembleDebug`.
- AC-2 (ubicuo): THE SYSTEM SHALL pasar tests con `gradlew :app:testDebugUnitTest`.
- AC-3 (ubicuo): THE SYSTEM SHALL pasar lint sin errores bloqueantes.
- AC-4 (evento): WHEN el usuario lance la app, THE SYSTEM SHALL mostrar pantalla inicial.
- AC-5 (ubicuo): THE SYSTEM SHALL tener Koin inicializado en Application class.
- AC-6 (ubicuo): THE SYSTEM SHALL tener Room con TestEntity y DAO.
- AC-7 (ubicuo): THE SYSTEM SHALL tener DataStore configurado.
- AC-8 (ubicuo): THE SYSTEM SHALL usar Material 3.
