# specs/ — Fuente de verdad (metodología SPEC)

- Una carpeta por spec: SPEC-NNN-slug/ con requirements.md, design.md y tasks.md.
- La carpeta docs/ del proyecto sigue siendo el contexto global; las specs la
  referencian, no la duplican.
- GATE HUMANO 1: el usuario aprueba requirements + design ANTES de emitir contratos.
- GATE HUMANO 2: el usuario acepta la ejecución ya auditada y la integra (merge).
- Recomendado partir con SPEC-000-diagnostico: estado real del repo vs docs/ y
  PHASES_PLAN.md, de ahí sale el backlog de mejoras priorizado.
