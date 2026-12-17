#!/usr/bin/env python3
# emit_spec_000.py - Emite la SPEC-000 y el primer contrato para Gemini
from pathlib import Path
import sys

ROOT = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path.cwd()
SPEC_DIR = ROOT / "specs" / "SPEC-000-diagnostico-inicial"
CONTRACTS_DIR = ROOT / "agents" / "gemini" / "contracts"
STATUS_FILE = ROOT / "agents" / "STATUS.md"

# Creamos carpetas
SPEC_DIR.mkdir(parents=True, exist_ok=True)
CONTRACTS_DIR.mkdir(parents=True, exist_ok=True)

# Helper para evitar problemas con los backticks en markdown
def write_md(path, text):
    path.write_text(text.replace("BT", "`"), encoding="utf-8", newline="\n")

# ==========================================
# 1. requirements.md
# ==========================================
REQ = """# SPEC-000 — Estado Cero del Proyecto · Requirements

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
- AC-1 (ubicuo): THE SYSTEM SHALL compilar con BTgradlew :app:assembleDebugBT.
- AC-2 (ubicuo): THE SYSTEM SHALL pasar tests con BTgradlew :app:testDebugUnitTestBT.
- AC-3 (ubicuo): THE SYSTEM SHALL pasar lint sin errores bloqueantes.
- AC-4 (evento): WHEN el usuario lance la app, THE SYSTEM SHALL mostrar pantalla inicial.
- AC-5 (ubicuo): THE SYSTEM SHALL tener Koin inicializado en Application class.
- AC-6 (ubicuo): THE SYSTEM SHALL tener Room con TestEntity y DAO.
- AC-7 (ubicuo): THE SYSTEM SHALL tener DataStore configurado.
- AC-8 (ubicuo): THE SYSTEM SHALL usar Material 3.
"""
write_md(SPEC_DIR / "requirements.md", REQ)

# ==========================================
# 2. design.md
# ==========================================
DESIGN = """# SPEC-000 — Estado Cero del Proyecto · Design

## 1. Enfoque (Estructura por features)
BT
com.arpc.shop/
├── core/ (di, database, datastore, theme)
├── features/ (home, recetario, planificador, compras)
└── ARPCShopApplication.kt
BT

## 2. Modelo de datos
Entidad dummy BTTestEntityBT para validar Room en la SPEC-000.

## 3. Decisiones
- Koin sobre Hilt: Más simple, decisión cerrada.
- Paquetes por feature: Escalabilidad.
- Room con Flow: Integración moderna con Compose.
"""
write_md(SPEC_DIR / "design.md", DESIGN)

# ==========================================
# 3. tasks.md
# ==========================================
TASKS = """# SPEC-000 — Estado Cero del Proyecto · Tasks

| ID | Tarea | AC | Agente | Contrato | Estado |
|---|---|---|---|---|---|
| T-001 | Setup Gradle KTS y dependencias | AC-1, AC-3 | GEM | C-GEM-0001-setup-base | CONTRATADA |
| T-002 | Estructura de paquetes | AC-1 | GEM | C-GEM-0001-setup-base | CONTRATADA |
| T-003 | Koin + Room + DataStore | AC-5, AC-6, AC-7 | GEM | C-GEM-0002-infraestructura | PENDIENTE |
| T-004 | UI Básica y Tema | AC-4, AC-8 | GEM | C-GEM-0003-ui-inicial | PENDIENTE |
"""
write_md(SPEC_DIR / "tasks.md", TASKS)

# ==========================================
# 4. Contrato C-GEM-0001-setup-base.md
# ==========================================
CONTRACT = """# Contrato C-GEM-0001 — Setup base y estructura del proyecto

| Campo | Valor |
|---|---|
| Spec | SPEC-000-diagnostico-inicial |
| Tareas | T-001, T-002 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-17 |
| Rama de trabajo | feat/spec-000-setup |

## 1. Objetivo
Crear la estructura base del proyecto Android con Gradle KTS, configurar el stack cerrado y generar la estructura de paquetes por features y core.

## 2. Contexto mínimo obligatorio
- specs/SPEC-000-diagnostico-inicial/design.md
- Stack cerrado: Kotlin 2.x, Compose + Material 3, Room, DataStore, Koin, ML Kit.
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
- Implementar lógica de Koin, Room o DataStore (solo preparar el terreno).
- Modificar el package name base (com.arpc.shop).
- Añadir dependencias fuera del stack acordado.

## 4. Restricciones técnicas
- PROHIBIDO subir versiones o agregar dependencias sin aprobación.
- Sin Hilt y sin Clean Architecture completa.

## 5. Entregables
- [ ] Código solo en archivos de 3.1
- [ ] report.md + diff.patch + logs/ en agents/gemini/executions/C-GEM-0001-setup-base/

## 6. Criterios de aceptación
- [ ] AC-1: El proyecto sincroniza en Android Studio sin errores de Gradle.
- [ ] AC-2: BTgradlew.bat :app:assembleDebugBT compila exitosamente.
- [ ] AC-3: La estructura de paquetes core/ y features/ existe bajo com.arpc.shop.

## 7. Verificación obligatoria
Ejecutar en terminal:
    gradlew.bat clean
    gradlew.bat :app:assembleDebug

## 8. Entrega
Depositar TODO en: agents/gemini/executions/C-GEM-0001-setup-base/

## 9. Reglas de ejecución
1. No salir del alcance.
2. Commits pequeños en la rama feat/spec-000-setup.
"""
write_md(CONTRACTS_DIR / "C-GEM-0001-setup-base.md", CONTRACT)

# ==========================================
# 5. Actualizar STATUS.md
# ==========================================
STATUS = """# Tablero de contratos (lo mantiene el asistente)

| Contrato | Spec | Tareas | Agente | Estado | Veredicto | Fecha |
|---|---|---|---|---|---|---|
| C-GEM-0001-setup-base | SPEC-000 | T-001, T-002 | Gemini | EMITIDO | PENDIENTE | 2026-12-17 |
"""
STATUS_FILE.write_text(STATUS, encoding="utf-8", newline="\n")

print("¡Éxito! SPEC-000 y Contrato C-GEM-0001 emitidos correctamente en el repo local.")