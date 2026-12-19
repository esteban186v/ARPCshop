# Tablero de contratos

| Contrato | Spec | Tareas | Agente | Estado | Veredicto | Fecha |
|---|---|---|---|---|---|---|
| C-GEM-0001-setup-base | SPEC-000 | T-001, T-002 | Gemini | APROBADO | OK | 2026-12-18 |
| C-GEM-0002-infraestructura | SPEC-000 | T-003 | Gemini | APROBADO | OK | 2026-12-18 |
| C-GEM-0003-ui-inicial | SPEC-000 | T-004 | Gemini | APROBADO_CON_OBS | OK | 2026-12-18 |
| C-GEM-0004-modelo-datos | SPEC-001 | T-001, T-002 | Gemini | APROBADO | OK | 2026-12-18 |
| C-CLD-0001-estructura-tipo | SPEC-001 | T-009 | Claude | APROBADO | OK | 2026-12-18 |
| C-CLD-0002-investigacion-parsing | SPEC-001 | T-010 | Claude | APROBADO | OK | 2026-12-18 |
| C-GEM-0005-lista-detalle | SPEC-001 | T-003..T-005 | Gemini | APROBADO | OK | 2026-12-18 |
| C-GEM-0006-formulario-variantes | SPEC-001 | T-006..T-008 | Gemini | APROBADO | OK | 2026-12-18 |
| C-GEM-0007-importacion | SPEC-001 | T-011, T-012 | Gemini | APROBADO | OK | 2026-12-19 |
| C-GEM-0008-homescreen | SPEC-001 | T-013 | Gemini | APROBADO | OK | 2026-12-18 |
| C-GEM-0009-modelo-planificador | SPEC-002 | T-001, T-002 | Gemini | APROBADO | OK | 2026-12-19 |
| C-GEM-0010-menu-lista-form | SPEC-002 | T-003, T-004 | Gemini | EJECUTADO | PENDIENTE | 2026-12-19 |
| C-GEM-0012-home-preparaciones | SPEC-002 | T-007, T-008 | Gemini | EMITIDO | PENDIENTE | 2026-12-19 |
| C-GEM-0010-menu-lista-form | SPEC-002 | T-003, T-004 | Gemini | RECHAZADO | Violación de alcance (HomeScreen) | 2026-12-19 |
| C-GEM-0010-R1-scope-fix | SPEC-002 | T-003, T-004 | Gemini | EMITIDO | PENDIENTE | 2026-12-19 |
| C-GEM-0011-detalle-confirmacion | SPEC-002 | T-005, T-006, T-011 | Gemini | APROBADO | OK | 2026-12-19 |
| C-GEM-0011-R1-test-ac4 | SPEC-002 | T-005 | Auditor+Usuario | APROBADO | OK | 2026-12-19 |
| C-GEM-0012-home-preparaciones | SPEC-002 | T-007, T-008 | Gemini | EMITIDO | PENDIENTE | 2026-12-19 |


## Notas

- Incidente de integración resuelto el 2026-12-19: main se reconstruyó desde
  `rescue/codigo` (4a50f5a) tras detectar que los merges de SPEC-001 nunca
  llegaron a main. Código y documentación verificados completos.
- SPEC-001 cerrada. SPEC-002 en curso (modelo de datos integrado).
- Orden de ejecución de SPEC-002 corregido: 0010 → 0011 → 0012 → 0013.