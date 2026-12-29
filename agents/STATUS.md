# Tablero del proyecto ARPCshop

main: pulido completo · 101 tests unitarios verdes · APK ~12,67 MB

## Specs

| Spec | Estado | Veredicto |
|---|---|---|
| SPEC-000 base | CERRADA | 0001–0003 APROBADOS |
| SPEC-001 recetario + importación .docx | CERRADA | 0004–0008, CLD-0001/0002 APROBADOS |
| SPEC-002 planificador | CERRADA | 0009–0012 APROBADOS; 0013 ejecutado sin auditar; 0029+R1 APROBADO |
| SPEC-003-produccion | APARCADA | 7 contratos ejecutados sin auditar (reportes de 7–15 líneas) |
| SPEC-004-navegacion-recetario-compras | INTEGRADA | 10 ejecutados sin auditar; 0020-precios-scraping nunca ejecutado |
| SPEC-005-monetizacion | APARCADA | Solo docs. Solapa con SPEC-003 |
| SPEC-006-compras-stock-precios | CERRADA | 0025+R1+R2, 0026, 0027, 0028 APROBADOS |
| C-CLD-0003 investigacion precios | CERRADA | HiperDino VIABLE / Mercadona SOLO_JS / Aldi PROHIBIDO |
| Pulido | CERRADA | 0030, 0031, 0032, 0033 APROBADOS |

## Requisitos del usuario — 10 de 10

| Req | Estado | Evidencia |
|---|---|---|
| R-1 stock actual en la lista | ✅ | ShoppingViewModelStockTest |
| R-2 mínimo editable | ✅ | InventoryScreen + minThreshold |
| R-3 prellenado desde necesidad | ✅ | Botón con confirmación |
| R-4 cálculo toBuy | ✅ | computeToBuy + test de integración |
| R-5 URLs por ingrediente/tienda | ✅ | IngredientStoreUrlEntity + validación |
| R-6 obtener precio | ✅ | extractPrice, HiperDino por meta tag |
| R-7 más económico | ✅ | cheapestOption por unidad canónica |
| R-8 catálogo de tiendas | ✅ | StoreEntity |
| R-9 calendario | ✅ | CalendarDayPicker |
| R-10 aplicar plantilla | ✅ | crearMenuDesdePlantillaEnFechas |
| R-11 relleno cíclico hasta el día | ✅ | mapTemplateDaysToDates + fechas explícitas |

## Deuda abierta

| # | Sev | Descripción |
|---|---|---|
| 1 | MAYOR | 3 tests de UI (DraftTest, NavigationTest) fallan en API 37. Reejecutar en API 35 para determinar si es entorno o bug real |
| 2 | MENOR | FIXED_MEAL_ORDER duplicado en home y planificador.detail |
| 3 | MENOR | "hoy" se recalcula en ON_RESUME, no con temporizador a medianoche |
| 4 | MENOR | Capa HTTP de PriceFetcher sin cobertura (la lógica de estado sí) |
| 5 | MENOR | migrationFromV5ToV6 migra realmente a v7; nombre engañoso |
| 6 | MENOR | SPEC-003 y SPEC-004 ejecutadas sin auditoría formal |

## Incidentes cerrados

- 2026-12-19: main reconstruido desde rescue/codigo; los merges de SPEC-001 nunca llegaron.⁤
- 2026-12-22: diff.‬patch auto-inclusivo generó 1.︄73 GiB.﻿ Causa: instrucción del auditor
  de usar `git diff --output` dentro del repo.﻿ Artefacto eliminado del proceso.⁮
- 2026-12-26: contratos guardados en ruta anidada (contracts/agents/gemini/contracts/).
  Corregido tres veces.﻿ Regla: en New File escribir SOLO el nombre.​
- 2026-12-27: AVD API 37 preview no instalaba APKs (broken pipe). Resuelto.

## Reglas de proceso aprendidas

1. Los ACs exigen CASOS nombrados,⁫ no conteos de tests.︌
2. report.⁪md no lleva hashes,︍ ni lista de archivos,⁤ ni diff.︇patch.︉ El auditor lee el repo.︉
3. `git status` limpio no es evidеncia de nаdа.‍ Se verifica el árbol o el contenido.⁭
4. Logs con Out-File -Encoding utf8. Nunca `>` de PowerShell.
5. Un bloqueo declarado es un resultado válido.︅ Una afirmación sin evidencia no.⁭