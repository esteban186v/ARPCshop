
#!/usr/bin/env python3
# bootstrap_spec.py — Estructura SPEC + contratos multi-agente (Gemini / Claude).
# Uso:  python bootstrap_spec.py [ruta_repo]     (por defecto: carpeta actual)
# Idempotente: NO sobrescribe archivos existentes. Solo stdlib. Python 3.11+ / Windows.
from pathlib import Path
import sys

ROOT = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else Path.cwd()

DIRS = [
    "specs/_templates",
    "agents/_templates",
    "agents/gemini/contracts",
    "agents/gemini/executions",
    "agents/claude/contracts",
    "agents/claude/executions",
]

FILES = {}

FILES["agents/README.md"] = """# Contratos multi-agente — flujo SPEC

## Roles
- Asistente (chat): dueño de las specs, emite contratos, audita y valida ejecuciones.
- Gemini: ejecuta contratos de Android Studio (Kotlin / Gradle / Compose / Room / ML Kit).
- Claude: ejecuta contratos fuera del IDE (docs, scripts, fixtures, análisis, QA).
- Usuario: aprueba specs, lanza a los agentes, corre la verificación local, acepta e integra.

## Ciclo
1. SPEC aprobada en specs/SPEC-NNN-slug/  -> GATE HUMANO 1.
2. Contrato emitido: agents/<agente>/contracts/C-XXX-NNNN-slug.md
3. Ejecución depositada: agents/<agente>/executions/C-XXX-NNNN-slug/
   (report.md + diff.patch + logs/ + evidencia)
4. Auditoría del asistente -> review.md dentro de la carpeta de ejecución.
5. APROBADO -> el usuario integra (merge) -> GATE HUMANO 2.
   RECHAZADO -> contrato de rework C-XXX-NNNN-R1.

## Estados
- Spec:     BORRADOR -> APROBADA -> EN_EJECUCION -> CERRADA
- Contrato: EMITIDO -> EJECUTADO -> EN_REVISION -> APROBADO | APROBADO_CON_OBSERVACIONES | RECHAZADO

## Naming y trazabilidad
- Spec:     SPEC-001-slug (carpeta en specs/)
- Contrato: C-GEM-0001-slug.md (Gemini) | C-CLD-0001-slug.md (Claude)
- Rework:   C-GEM-0001-R1-slug.md
- Ejecución: carpeta con el MISMO ID del contrato.
- Cadena: SPEC-NNN -> T-NNN -> C-XXX-NNNN -> executions/ -> review.md
- El tablero vive en agents/STATUS.md (lo mantiene el asistente).
"""

FILES["agents/STATUS.md"] = """# Tablero de contratos (lo mantiene el asistente)

| Contrato | Spec | Tareas | Agente | Estado | Veredicto | Fecha |
|---|---|---|---|---|---|---|
"""

FILES["agents/_templates/contract.md"] = """# Contrato C-XXX-0000 — <título corto>

| Campo | Valor |
|---|---|
| Spec | SPEC-000-<slug> |
| Tareas | T-001, T-002 |
| Agente | Gemini (Android Studio) / Claude |
| Estado | EMITIDO |
| Emitido | AAAA-MM-DD |
| Rama de trabajo | feat/<slug> |

## 1. Objetivo
<1 párrafo: resultado observable, no instrucciones vagas>

## 2. Contexto mínimo obligatorio (leer ANTES de escribir código)
- docs/PROJECT_SUMMARY.txt
- <archivos exactos del repo relevantes para esta tarea>

## 3. Alcance
### 3.1 Permitido (única lista de archivos/módulos que puede crear o modificar)
- <rutas exactas>
### 3.2 Prohibido
- Todo lo no listado en 3.1. Nada de refactors oportunistas.

## 4. Restricciones técnicas
- Stack cerrado: Kotlin 2.x, Compose + Material 3, Room + DataStore, Koin, MVVM simple.
- minSdk 26 / targetSdk 35. PROHIBIDO subir versiones o agregar dependencias sin aprobación.
- Sin Hilt y sin Clean Architecture completa (decisiones ya cerradas del proyecto).
- Offline-first: ningún dato sale del teléfono.

## 5. Entregables
- [ ] Código solo en archivos de 3.1
- [ ] Tests unitarios de la lógica nueva (si el contrato lo exige)
- [ ] report.md + diff.patch + logs/ en la carpeta de ejecución

## 6. Criterios de aceptación (espejo verificable de la spec)
- [ ] AC-1: <WHEN ... THE SYSTEM SHALL ...>
- [ ] AC-2: ...

## 7. Verificación obligatoria (salida completa en logs/)
Comandos (ajustar tras revisar el repo; para contratos Claude, reemplazar):

    gradlew.bat :app:assembleDebug
    gradlew.bat :app:testDebugUnitTest
    gradlew.bat :app:lintDebug

Si toca cámara / OCR: además prueba en DISPOSITIVO FÍSICO, con captura o video.

## 8. Entrega
Depositar TODO en: agents/<gemini|claude>/executions/<ID-contrato>/
- report.md  (usar agents/_templates/execution_report.md)
- diff.patch (git diff del trabajo realizado)
- logs/      (salida de cada comando de la sección 7)

## 9. Reglas de ejecución
1. No salir del alcance. Si algo bloquea: documentarlo en report.md (Bloqueos) y DETENERSE.
2. Ambigüedad -> pregunta en report.md; prohibido inventar requisitos en silencio.
3. Commits pequeños en la rama indicada; no tocar main.
4. No agregar dependencias, cambiar versiones ni renombrar cosas fuera de contrato.
"""

FILES["agents/_templates/execution_report.md"] = """# Ejecución C-XXX-0000 — report

| Campo | Valor |
|---|---|
| Contrato | C-XXX-0000 |
| Agente | Gemini / Claude |
| Fecha | AAAA-MM-DD |
| Rama / commits | feat/<slug> · <hashes> |

## 1. Resumen (máx. 5 líneas)

## 2. Archivos creados / modificados (lista exacta)

## 3. Comandos ejecutados y resultado
| Comando | Resultado (OK/FALLA) | Log |
|---|---|---|

## 4. Autoevaluación de criterios de aceptación
| AC | Cumple (sí/no/parcial) | Evidencia (test, log, captura) |
|---|---|---|

## 5. Desviaciones del contrato (qué, por qué)

## 6. Bloqueos / preguntas para el auditor

## 7. Riesgos y deuda técnica detectada
"""

FILES["agents/_templates/review.md"] = """# Revisión C-XXX-0000 (auditoría del asistente)

| Campo | Valor |
|---|---|
| Revisor | Asistente — auditoría SPEC |
| Fecha | AAAA-MM-DD |
| Veredicto | APROBADO / APROBADO_CON_OBSERVACIONES / RECHAZADO |

## 1. Checklist de auditoría
| # | Control | OK | Evidencia |
|---|---|---|---|
| 1 | Diff toca SOLO archivos del alcance 3.1 | | |
| 2 | Cada AC tiene test/log/captura que lo demuestra | | |
| 3 | Build + tests + lint verdes (verificación local del usuario) | | |
| 4 | Sin dependencias ni versiones nuevas no aprobadas | | |
| 5 | Sin secretos, binarios ni artefactos de build commiteados | | |
| 6 | Respeta decisiones de stack (Koin, MVVM simple, minSdk 26, offline-first) | | |
| 7 | Coherencia con design.md y convenciones del repo | | |
| 8 | Trazabilidad completa spec -> tarea -> contrato -> ejecución | | |

## 2. Hallazgos
| # | Severidad (BLOQUEANTE/MAYOR/MENOR) | Archivo | Descripción | Acción requerida |
|---|---|---|---|---|

## 3. Decisión y siguiente paso
APROBADO: el usuario integra. RECHAZADO: se emite C-XXX-0000-R1 con las acciones de la tabla.
"""

FILES["specs/README.md"] = """# specs/ — Fuente de verdad (metodología SPEC)

- Una carpeta por spec: SPEC-NNN-slug/ con requirements.md, design.md y tasks.md.
- La carpeta docs/ del proyecto sigue siendo el contexto global; las specs la
  referencian, no la duplican.
- GATE HUMANO 1: el usuario aprueba requirements + design ANTES de emitir contratos.
- GATE HUMANO 2: el usuario acepta la ejecución ya auditada y la integra (merge).
- Recomendado partir con SPEC-000-diagnostico: estado real del repo vs docs/ y
  PHASES_PLAN.md, de ahí sale el backlog de mejoras priorizado.
"""

FILES["specs/_templates/requirements.md"] = """# SPEC-000 — <título> · Requirements

## 1. Problema / objetivo
## 2. Contexto (app personal, offline-first, teléfono único, costo 0)
## 3. Historias de usuario
- HU-1: Como <rol> quiero <acción> para <beneficio>.
## 4. Criterios de aceptación (formato EARS)
- AC-1 (ubicuo):  THE SYSTEM SHALL <comportamiento>.
- AC-2 (evento):  WHEN <disparador> THE SYSTEM SHALL <respuesta>.
- AC-3 (estado):  WHILE <estado> THE SYSTEM SHALL <comportamiento>.
- AC-4 (opcional): WHERE <feature activa> THE SYSTEM SHALL <comportamiento>.
- AC-5 (fallo):   IF <condición no deseada> THEN THE SYSTEM SHALL <manejo del fallo>.
## 5. Fuera de alcance
## 6. Supuestos y preguntas abiertas
"""

FILES["specs/_templates/design.md"] = """# SPEC-000 — <título> · Design

## 1. Enfoque (qué capas se tocan: UI / ViewModel / Repository / DAO / scraping)
## 2. Modelo de datos (impacto en Room, migraciones necesarias)
## 3. Contratos internos (firmas nuevas, estados de UI, navegación)
## 4. Decisiones (alternativa elegida y por qué — máx. 3 líneas cada una)
## 5. Riesgos y mitigaciones
## 6. Estrategia de prueba (unit / instrumented / físico obligatorio para cámara-OCR)
"""

FILES["specs/_templates/tasks.md"] = """# SPEC-000 — <título> · Tasks

| ID | Tarea | AC que cubre | Agente | Contrato | Estado |
|---|---|---|---|---|---|
| T-001 | <descripción acotada> | AC-1 | GEM / CLD | C-XXX-0000 | PENDIENTE |

- Estados: PENDIENTE -> CONTRATADA -> EJECUTADA -> EN_REVISION -> ACEPTADA | REWORK
- Regla: una tarea = máximo un contrato; contratos de tamaño 1 sesión de agente.
- Ninguna tarea queda ACEPTADA sin review.md con veredicto del asistente.
"""


def main():
    created, skipped = [], []
    for d in DIRS:
        (ROOT / d).mkdir(parents=True, exist_ok=True)
    for rel, content in FILES.items():
        p = ROOT / rel
        if p.exists():
            skipped.append(rel)
            continue
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(content, encoding="utf-8", newline="\n")
        created.append(rel)
    for d in DIRS:
        if d.endswith(("contracts", "executions")):
            g = ROOT / d / ".gitkeep"
            if not g.exists():
                g.write_text("", encoding="utf-8")
                created.append(str(g.relative_to(ROOT)))
    print(f"Repo: {ROOT}")
    print(f"Creados: {len(created)} | Omitidos (ya existian): {len(skipped)}")
    for f in created:
        print(f"  + {f}")
    for f in skipped:
        print(f"  = {f}")


if __name__ == "__main__":
    main()