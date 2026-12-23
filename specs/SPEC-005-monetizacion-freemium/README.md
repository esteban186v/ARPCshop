# SPEC-005 · Monetización Freemium

**Estado:** Borrador · Pendiente de Gate Humano 1  
**Alcance inicial:** Pro Local de pago único  
**Siguientes fases:** medición y afiliación aprobada; Pro Sync como contrato separado antes de implementar nube.

## Archivos

- [requirements.md](requirements.md): objetivo, historias y criterios verificables.
- [design.md](design.md): arquitectura, límites de datos, decisiones y riesgos.
- [tasks.md](tasks.md): fases y tareas propuestas, aún sin contratos emitidos.
- [go-to-market.md](go-to-market.md): métricas, experimentos y condiciones de salida por fase.
- [production-runbook.md](production-runbook.md): pasos de build, firma, pruebas, tracks, producción, medición y reversión.

## Gate y reglas de ejecución

Gate 1 debe aprobar requisitos y diseño. Después se crean contratos acotados para Pro Local. La afiliación se contrata por país y por proveedor solo después de comprobar términos vigentes que permitan apps Android. Pro Sync requiere aprobar requisitos de servicio, privacidad, seguridad y borrado en un gate posterior; no se habilita con esta aprobación.

La política del repositorio en `specs/README.md` sigue aplicando: no se marca una tarea aceptada sin su `review.md`.
