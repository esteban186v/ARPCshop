#!/usr/bin/env python3
# emit_contract_0002.py - Emite el contrato de infraestructura para Gemini
from pathlib import Path
import sys

ROOT = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path.cwd()
CONTRACTS_DIR = ROOT / "agents" / "gemini" / "contracts"
STATUS_FILE = ROOT / "agents" / "STATUS.md"

CONTRACTS_DIR.mkdir(parents=True, exist_ok=True)

def write_md(path, text):
    path.write_text(text.replace("BT", "`"), encoding="utf-8", newline="\n")

CONTRACT = """# Contrato C-GEM-0002 — Infraestructura Core (Koin, Room, DataStore)

| Campo | Valor |
|---|---|
| Spec | SPEC-000-diagnostico-inicial |
| Tareas | T-003 (Configurar Koin + Room + DataStore) |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-18 |
| Rama de trabajo | feat/spec-000-infra |

## 1. Objetivo
Implementar la capa de infraestructura `core` utilizando Koin para inyección de dependencias, Room para persistencia local y DataStore para preferencias. Todo debe estar conectado y funcional mediante tests unitarios.

## 2. Contexto mínimo obligatorio
- `specs/SPEC-000-diagnostico-inicial/design.md`
- Stack: Koin 4.0.0, Room 2.6.1, DataStore 1.1.1.
- Estructura de paquetes ya creada en `com.arpc.shop.core`.

## 3. Alcance
### 3.1 Permitido
- `app/src/main/java/com/arpc/shop/ARPCShopApplication.kt` (Inicializar Koin)
- `app/src/main/java/com/arpc/shop/core/di/` (Módulos de Koin)
- `app/src/main/java/com/arpc/shop/core/database/` (Entidades, DAOs, Database)
- `app/src/main/java/com/arpc/shop/core/datastore/` (Wrappers de DataStore)
- `app/src/test/java/com/arpc/shop/` (Tests unitarios de infraestructura)
- `app/build.gradle.kts` (SOLO para añadir plugin KSP si es necesario para Room)

### 3.2 Prohibido
- Implementar pantallas de UI (Compose) todavía.
- Implementar lógica de negocio (features).
- Cambiar versiones de librerías.

## 4. Detalles de Implementación

### A. Room (Base de Datos)
1. Crear `TestEntity` con campos: `id` (Long, PK), `name` (String), `createdAt` (Long).
2. Crear `TestDao` con métodos: `insert`, `getAll` (Flow).
3. Crear `AppDatabase` (RoomDatabase).
4. Crear `DatabaseModule` en Koin que provea el singleton de la base de datos y el DAO.

### B. DataStore (Preferencias)
1. Crear `UserPreferences` (o similar) usando `preferencesDataStore`.
2. Crear `DataStoreModule` en Koin.

### C. Koin (DI)
1. Inicializar `startKoin` en `ARPCShopApplication`.
2. Cargar los módulos creados.

## 5. Entregables
- [ ] Código fuente en los paquetes `core/...`.
- [ ] Test unitario simple que verifique que Koin inyecta correctamente el DAO y el DataStore.
- [ ] `report.md` + `diff.patch` + `logs/` en la carpeta de ejecución.

## 6. Criterios de aceptación
- [ ] AC-5: Koin inicializado en Application class sin crashes.
- [ ] AC-6: Room configurado y migraciones listas (versión 1).
- [ ] AC-7: DataStore accesible vía Koin.
- [ ] AC-Nuevo: `gradlew test` pasa exitosamente verificando la inyección.

## 7. Verificación obligatoria
    gradlew :app:testDebugUnitTest
    gradlew :app:assembleDebug
"""

write_md(CONTRACTS_DIR / "C-GEM-0002-infraestructura.md", CONTRACT)

STATUS = """# Tablero de contratos (lo mantiene el asistente)

| Contrato | Spec | Tareas | Agente | Estado | Veredicto | Fecha |
|---|---|---|---|---|---|---|
| C-GEM-0001-setup-base | SPEC-000 | T-001, T-002 | Gemini | APROBADO | OK | 2026-12-18 |
| C-GEM-0002-infraestructura | SPEC-000 | T-003 | Gemini | EMITIDO | PENDIENTE | 2026-12-18 |
"""
STATUS_FILE.write_text(STATUS, encoding="utf-8", newline="\n")

print("¡Contrato C-GEM-0002 emitido! Listo para Gemini.")