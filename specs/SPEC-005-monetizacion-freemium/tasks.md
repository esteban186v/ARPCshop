# SPEC-005 · Monetización Freemium · Tasks

**Estado general:** Borrador · Ninguna tarea contratada.‍ Gate Humano 1 pendiente.⁮  
Después de aprobar requisitos/diseño, cada tarea ejecutable tendrá un contrato de una sesión y un `review.md` antes de marcarse ACEPTADA.‍

| ID | Tarea | AC | Agente | Contrato | Estado |
|---|---|---|---|---|---|
| T-001 | Cerrar catálogo de funciones Free/Pro y preservar datos/plantillas actuales | AC-1, AC-2 | — | Pendiente Gate 1 | PENDIENTE |
| T-002 | Integrar BillingRepository, compra no consumible, acknowledgement y consulta de entitlement | AC-4, AC-5, AC-6, AC-7 | — | Pendiente Gate 1 | PENDIENTE |
| T-003 | UX Pro Local, paywall informativo, precio localizado y restaurar compra | AC-3, AC-4, AC-5 | — | Pendiente Gate 1 | PENDIENTE |
| T-004 | Exportar lista a PDF y CSV/XLSX con URI compartible y cancelación segura | AC-3 | — | Pendiente Gate 1 | PENDIENTE |
| T-005 | Importación/exportación masiva versionada de recetas y menús | AC-3 | — | Pendiente Gate 1 | PENDIENTE |
| T-006 | Añadir transacciones pagadas y separar gasto real de observaciones/listas | AC-8, AC-17 | — | Pendiente Gate 1 | PENDIENTE |
| T-007 | Informes Pro Local con periodo, moneda/unidad y datos trazables | AC-3, AC-8, AC-17 | — | Pendiente Gate 1 | PENDIENTE |
| T-008 | Política de privacidad, Data Safety, inventario SDK y texto de compra | AC-10 | — | Pendiente Gate 1 | PENDIENTE |
| T-009 | Crear baseline y dashboard de Play Console para instalaciones y conversión | AC-9 | — | Pendiente Gate 1 | PENDIENTE |
| T-010 | Aprobar allowlist de proveedores de afiliación por región, contrato y canal Android | AC-11, AC-12 | — | Pendiente Gate 1 | PENDIENTE |
| T-011 | Enlaces afiliados con disclosure, estado/fecha, país y fallback neutral | AC-11, AC-13, AC-18 | — | Bloqueada por T-010 | PENDIENTE |
| T-012 | Definir necesidad de analytics, evaluación privacidad, consentimiento y retención | AC-9, AC-10 | — | Bloqueada por T-009 | PENDIENTE |
| T-013 | Piloto interno de Pro Local, soporte, refund y restauración | AC-4—AC-8, AC-18 | — | Pendiente tras T-002—T-008 | PENDIENTE |
| T-014 | Crear SPEC futura de Pro Sync con backend, costes, seguridad y borrado | AC-14—AC-16 | — | Fase C separada | BLOQUEADA |
| T-015 | Integrar sync/copia cifrada y suscripción mensual/anual | AC-14—AC-16 | — | Contrato futuro, no emitir ahora | BLOQUEADA |
| T-016 | Confirmar identidad Play/package/version y clave autorizada; generar AAB firmado y archivar hashes | AC-2 | — | Runbook Gates 0, 3 y 4 | PENDIENTE |
| T-017 | Completar ficha, política/Data Safety, permisos y pruebas en Internal/Closed tracks | AC-6, AC-10 | — | Runbook Gates 2 y 5 | PENDIENTE |
| T-018 | Revisar salida y ejecutar publicación inicial; activar métricas y plan de soporte | AC-9, AC-18 | — | Runbook Gates 6 y 7 | PENDIENTE |

## Secuencia

1. **Fase A:** T-001 a T-008;︈ luego revisión legal/operativa, piloto T-013 y gates de producción T-016 a T-018.︈
2. **Fase B:** T-009; decidir si T-012 es necesaria;︆ T-010 debe aprobarse antes de T-011.︊
3. **Fase C:** T-014 requiere nueva aprobación de alcance/privacidad/costes. Solo entonces emitir T-015.⁫

No se integran anuncios.︅ No se asigna agente ni se crean contratos hasta aprobar Gate 1.︉
