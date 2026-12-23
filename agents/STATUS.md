# Tablero de contratos

| Contrato | Spec | Estado | Veredicto | Nota |
|---|---|---|---|---|
| C-GEM-0001-setup-base | SPEC-000 | APROBADO | OK | |
| C-GEM-0002-infraestructura | SPEC-000 | APROBADO | OK | |
| C-GEM-0003-ui-inicial | SPEC-000 | APROBADO_CON_OBS | OK | |
| C-GEM-0004-modelo-datos | SPEC-001 | APROBADO | OK | |
| C-CLD-0001-estructura-tipo | SPEC-001 | APROBADO | OK | |
| C-CLD-0002-investigacion-parsing | SPEC-001 | APROBADO | OK | |
| C-GEM-0005-lista-detalle | SPEC-001 | APROBADO | OK | |
| C-GEM-0006-formulario-variantes | SPEC-001 | APROBADO | OK | |
| C-GEM-0007-importacion | SPEC-001 | APROBADO | OK | |
| C-GEM-0008-homescreen | SPEC-001 | APROBADO | OK | |
| C-GEM-0009-modelo-planificador | SPEC-002 | APROBADO | OK | |
| C-GEM-0010-menu-lista-form | SPEC-002 | APROBADO (vía R1) | OK | |
| C-GEM-0010-R1-scope-fix | SPEC-002 | APROBADO_CON_OBS | OK | |
| C-GEM-0011-detalle-confirmacion | SPEC-002 | APROBADO | OK | |
| C-GEM-0011-R1-test-ac4 | SPEC-002 | APROBADO | OK | |
| C-GEM-0012-home-preparaciones | SPEC-002 | APROBADO_CON_OBS | OK | |
| C-GEM-0013-plantillas | SPEC-002 | EJECUTADO | SIN AUDITAR | Versión sin calendario |
| C-GEM-0014-migraciones | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | Reporte de 9 líneas |
| C-GEM-0015-ciclo | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | Reporte de 9 líneas |
| C-GEM-0016-borrador | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | Reporte de 9 líneas |
| C-GEM-0017-interfaz | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | Reporte de 7 líneas |
| C-GEM-0018-privacidad | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | Reporte de 7 líneas |
| C-GEM-0019-regresion | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | Logs reales, reporte 15 líneas |
| C-GEM-0020-firma | SPEC-003-produccion | EJECUTADO | SIN AUDITAR | bundletool.log 1047 líneas |
| C-GEM-0014-navegacion | SPEC-004 | EJECUTADO | SIN AUDITAR | Bottom nav + compras |
| C-GEM-0015-variantes | SPEC-004 | EJECUTADO | SIN AUDITAR | |
| C-GEM-0016-unidades | SPEC-004 | EJECUTADO | SIN AUDITAR | COMMON_UNITS = catálogo, NO conversión |
| C-GEM-0017-feedback | SPEC-004 | EJECUTADO | SIN AUDITAR | |
| C-GEM-0018-compras | SPEC-004 | EJECUTADO | SIN AUDITAR | Lista sin stock |
| C-GEM-0019-inventario | SPEC-004 | EJECUTADO | SIN AUDITAR | minThreshold existe |
| C-GEM-0020-precios-scraping | SPEC-004 | EMITIDO | NO EJECUTADO | Precios solo manuales |
| C-GEM-0021-confirmacion-diaria | SPEC-004 | EJECUTADO | SIN AUDITAR | |
| C-GEM-0022-categorias-menu | SPEC-004 | EJECUTADO | SIN AUDITAR | |
| C-GEM-0023-resumen-stock | SPEC-004 | EJECUTADO | SIN AUDITAR | |
| C-GEM-0024-precios-scraping-persistencia | SPEC-004 | EJECUTADO | SIN AUDITAR | Room v4→v5 |
| C-GEM-0025-cimiento-datos | SPEC-006 | EMITIDO | PENDIENTE | ingredientId + conversiones |

## Specs

| Spec | Estado |
|---|---|
| SPEC-000 base | CERRADA |
| SPEC-001 recetario | CERRADA |
| SPEC-002 planificador | 90% — falta calendario + plantilla cíclica |
| SPEC-003-produccion | Ejecutada sin auditar. Aparcada (comercialización futura) |
| SPEC-004-navegacion-recetario-compras | Ejecutada sin auditar. Base de SPEC-006 |
| SPEC-005-monetizacion-freemium | Solo docs. Aparcada, solapa con SPEC-003 |
| SPEC-006-compras-stock-precios | EN CURSO — requisitos nuevos R-1..R-8 |

## Deuda registrada

| # | Sev | Descripción |
|---|---|---|
| D-1 | MAYOR | Uniones por nombre de texto, no por ingredientId |
| D-2 | MAYOR | Sin conversión de unidades (COMMON_UNITS es solo catálogo) |
| D-3 | MAYOR | runBlocking dentro del Flow en MenuDetailViewModel |
| D-4 | MENOR | compileSdk 36 con AGP 8.7.3 (probado hasta 35) |
| D-5 | MENOR | Locale(String,String) deprecado ×3 |
| D-6 | MENOR | Modifier.menuAnchor() deprecado ×2 |
| D-7 | MENOR | Icons.Filled.List deprecado |
| D-8 | MENOR | FIXED_MEAL_ORDER duplicado en home y planificador.detail |
| D-9 | MENOR | today se fija al construir HomeViewModel; no rota a medianoche |
| D-10 | MENOR | ML Kit OCR incluido en el build pero sin uso |

## Incidentes cerrados

- 2026-12-19: main reconstruido desde rescue/codigo (merges de SPEC-001 nunca llegaron).
- 2026-12-22: diff.patch auto-inclusivo generó 1.73 GiB. Causa: instrucción del auditor
  de usar `git diff --output` dentro del repo. Eliminado del proceso. Rama consolidada
  sin diff.patch, push de 531 KiB exitoso.