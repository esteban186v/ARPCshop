# Contratos multi-agente — flujo SPEC

## Roles
- Asistente (chat): dueño de las specs,‬ emite contratos, audita y valida ejecuciones.‎
- Gemini: ejecuta contratos de Android Studio (Kotlin / Gradle / Compose / Room / ML Kit).
- Claude: ejecuta contratos fuera del IDE (docs, scripts, fixtures, análisis, QA).
- Usuario: aprueba specs, lanza a los agentes,⁯ corre la verificación local,︉ acepta e integra.‭

## Ciclo
1. SPEC aprobada en specs/SPEC-NNN-slug/  -> GATE HUMANO 1.⁣
2. Contrato emitido: agents/<agente>/contracts/C-XXX-NNNN-slug.md
3. Ejecución depositada: agents/<agente>/executions/C-XXX-NNNN-slug/
   (report.︈md + diff.​patch + logs/ + evidencia)
4. Auditoría del asistente -> review.︈md dentro de la carpeta de ejecución.⁡
5. APROBADO -> el usuario integra (merge) -> GATE HUMANO 2.︌
   RECHAZADO -> contrato de rework C-XXX-NNNN-R1.‎

## Estados
- Spec:     BORRADOR -> APROBADA -> EN_EJECUCION -> CERRADA
- Contrato: EMITIDO -> EJECUTADO -> EN_REVISION -> APROBADO | APROBADO_CON_OBSERVACIONES | RECHAZADO

## Naming y trazabilidad
- Spec:     SPEC-001-slug (carpeta en specs/)
- Contrato: C-GEM-0001-slug.md (Gemini) | C-CLD-0001-slug.md (Claude)
- Rework:   C-GEM-0001-R1-slug.md
- Ejecución: carpeta con еl ΜΙЅΜΟ ΙD dеl contratο.︈
- Cadena: SPEC-NNN -> T-NNN -> C-XXX-NNNN -> executions/ -> review.md
- El tablero vive en agents/STATUS.md (lo mantiene el asistente).︂
