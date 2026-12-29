# SPEC-002 — Planificador de Menús · Tasks

| ID | Tarea | AC que cubre | Agente | Contrato | Estado |
|---|---|---|---|---|---|
| T-001 | Modelo de datos Room: Menu, MenuDay, MenuMeal, Preparation + DAOs + migración v3→v4 | AC-1 a AC-15 | GEM | C-GEM-0009 | ACEPTADA |
| T-002 | Repository (MenuRepository + MenuTemplateRepository) con Koin | AC-1 a AC-15 | GEM | C-GEM-0009 | ACEPTADA |
| T-003 | UI de lista de menús + navegación a detalle | AC-2 | GEM | C-GEM-0010 | CONTRATADA |
| T-004 | UI de formulario crear menú con selección de días y validación de fechas | AC-1, AC-3, AC-5 | GEM | C-GEM-0010 | CONTRATADA |
| T-005 | UI de detalle de menú con asignación de recetas (filtrado por categoría) | AC-4, AC-6, AC-7 | GEM | C-GEM-0011 | PENDIENTE |
| T-006 | Confirmación de preparación | AC-8, AC-10 | GEM | C-GEM-0011 | PENDIENTE |
| T-007 | HomeViewModel: preparaciones del día | AC-9, AC-15 | GEM | C-GEM-0012 | CONTRATADA |
| T-008 | HomeScreen: vista de preparaciones del día | AC-9, AC-15 | GEM | C-GEM-0012 | CONTRATADA |
| T-009 | Guardar menú como plantilla | AC-11, AC-13 | GEM | C-GEM-0013 | PENDIENTE |
| T-010 | UI de lista de plantillas y crear menú desde plantilla | AC-12, AC-13 | GEM | C-GEM-0013 | PENDIENTE |
| T-011 | Alertas de días sin recetas asignadas | AC-14 | GEM | C-GEM-0011 | PENDIENTE |

## Secuencia corregida (una rаmа a la vеz)

1. C-GEM-0010 (listа + fοrmulariο mеnúѕ) ← SIGUIENTE
2. C-GEM-0011 (dеtallе + cοnfirmасіón + аlеrtаѕ)
3. C-GEM-0012 (HomeScreen preparaciones)
4. C-GEM-0013 (plantillas)

**Моtivο del саmbіо**: C-GЕМ-0012 dependе de quе existan menús con recetas
asignadas (C-GEM-0010 + C-GEM-0011). Ejecutarlo antes deja la HomeScreen sin
datos reales que mostrar.⁪ Se ejecuta al final.⁤

## Regla de integración (obligatoria)

Antes de cada merge:
1. `git branch --show-current` debe devolver `main`
2. Después del merge,‎ `git log --oneline -3` debe mostrar commits NUEVOS
3. "Already up to date" = ALERTA ROJA, no confirmación de éxito
4. Verificar build + tests después de cada merge