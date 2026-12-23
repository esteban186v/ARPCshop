# SPEC-005 · Monetización Freemium · Design

**BORRADOR · Pendiente de Gate Humano 1.**

## 1. Enfoque

### Fase A · Pro Local

- Integrar Play Billing Library detrás de una interfaz `BillingRepository`; la UI consulta un `ProEntitlement` y no habla directamente con Billing.
- Producto no consumible único para Pro Local. Conceder entitlement solo tras compra confirmada y acknowledgement correcto; consultar compras existentes al iniciar/reanudar para restauración.
- Guardar una caché de entitlement para funcionamiento offline. La caché no reemplaza la consulta de Billing ni sirve como fuente para conceder una compra nueva.
- Añadir exportadores PDF y CSV/XLSX, importación/exportación masiva y analítica local. Las funciones existentes permanecen disponibles y no se migran fuera de Room.
- Desacoplar interfaz premium del origen de pago para permitir pruebas con fake Billing y fallos simulados.

### Fase B · Medición y afiliación

- Medir instalaciones, adquisición y estadísticas de ficha en Google Play Console; compras/cancelaciones mediante reportes de Play.
- No añadir Firebase/GA por defecto. Si los informes nativos no bastan, presentar propuesta de SDK con esquema de eventos, retención, destino, base legal/consentimiento y actualización de Data Safety antes de integrarlo.
- Añadir `AffiliateProvider` con metadatos de país, comercio, formato de enlace, vigencia de términos, disclosure y última verificación. Solo habilitar proveedores con aceptación expresa del canal Android/app.
- Usar enlaces salientes a tiendas. No descargar catálogo ni automatizar extracción. Separar visualmente afiliado de precio manual/observado.

### Fase C · Pro Sync (spec/contrato futuro)

- Servicio de identidad y sync independiente del repositorio local, con sincronización idempotente y conflictos resueltos explícitamente.
- Backups cifrados, versionados y restaurables. Implementar exportación y borrado de cuenta/datos antes de cobrar por el servicio.
- Pro Sync requiere coste por usuario estimado, objetivos de disponibilidad, límites, soporte, región de datos y plan de migración/retirada.
- Mantener Pro Local y el núcleo gratuito utilizables si el backend se cae o se cierra el servicio.

## 2. Modelo de datos y entitlements

- No requiere migración Room para Pro Local si el entitlement se deriva de Billing; no guardar tokens de compra ni secretos en la base de datos de la app.
- `ProEntitlement`: `isProLocal`, `productId`, `purchaseState`, `isAcknowledged`, `verifiedAt`, `source`; el token sensible queda en memoria y se entrega a la verificación requerida por Billing.
- Evento de compra con estados `pending`, `purchased`, `acknowledged`, `revoked` y `error`; UI nunca trata `pending` como Pro.
- Compras domésticas: entidad `PurchaseTransaction` con artículo/ingrediente, tienda, cantidad/unidad, importe, moneda, fecha, fuente y referencia opcional. Separar de `PriceObservation` y de lista planificada.
- Exportación deberá incluir versión de formato, locale, zona horaria, unidades y campos requeridos; importación validará preview, duplicados, relaciones y rollback.
- Pro Sync no reutilizará Room como fuente compartida ni se añadirá hasta su contrato futuro.

## 3. Contratos internos

- `BillingRepository`: `connect()`, `queryProducts()`, `queryEntitlements()`, `purchase(productId, activity)`, `acknowledge(purchaseToken)`, `restore()` y `purchaseEvents: Flow<BillingEvent>`.
- `ProFeatureGate`: expone estado gratuito/Pro y causa de estado pendiente/error; no implementa cobro.
- `ExportRepository`: exporta lista/recetas/menús con resultado éxito, cancelación, formato inválido o error de escritura.
- `AffiliateProviderRepository`: devuelve únicamente fuentes vigentes permitidas para regionCode; cada enlace conserva disclosure y tienda.
- Analítica, si se autoriza: eventos sin texto de recetas ni ingredientes (`app_open`, `feature_open`, `pro_offer_view`, `purchase_success`, `subscription_cancel`), IDs agregados no persistentes y retención corta.

## 4. Decisiones

- Compra única para utilidades locales permanentes; suscripción para nube o valor continuado. No vender las mismas funciones como lifetime y suscripción con promesas ambiguas.
- Mantener freemium local-first: el fallo de Play, red o proveedor nunca bloquea lectura/edición local.
- Fase B empieza con métricas agregadas de Play Console; no añade analytics hasta demostrar que son necesarias.
- Afiliados son complementarios, no base del forecast. Revisión humana y contractual por tienda, región y formato de enlace.
- Sin scraping para obtener afiliados ni para poblar precios.
- Ads excluidos para preservar privacidad, modo offline y continuidad durante cocina.

## 5. Riesgos y mitigaciones

- Compra no restaurada o reembolso: consultar Billing al reanudar, acknowledgement, pruebas de pending/refund/reinstall y fallback gratuito sin borrado.
- Pérdida de datos importados/exportados: formato versionado, preview, backup previo y pruebas round-trip con datos grandes y acentos/unidades.
- Informe que confunda precio observado con gasto: entidad/transacción diferenciada y etiquetas “observado”, “estimado” y “pagado”.
- Afiliado vencido o no autorizado: allowlist versionada, expiración, kill switch remoto/configurable y prueba manual antes de cada activación.
- Privacidad Play incorrecta: inventario de SDKs y datos, política pública e interna, revisión Data Safety y consentimiento antes del rollout.
- Suscripción con coste superior a ingreso: no abrir Pro Sync hasta calcular infraestructura, comisión Play, impuestos, soporte y umbral de equilibrio.
- Venta por única vez de una función recurrente: Pro Local no incluye hosting/sync; Pro Sync ofrece cancelación y servicio continuado.

## 6. Estrategia de prueba

- Unitarias: estados Billing, restauración, acknowledgement idempotente, gating, precio localizado, refund, errores y concurrencia.
- Instrumentadas: flujo purchase pending/success/cancel/restore con Play Billing test cards; datos locales preservados.
- Exportación: round-trip, formatos, permisos URI, escritura cancelada, archivo corrupto, versión futura y dataset grande.
- Room: compras reales persistidas y gastos por moneda/periodo, migración si se amplía esquema.
- Afiliación: fixtures de allowlist vigente/expirada/país no permitido; disclosure visible; enlace externo exacto; sin tráfico automatizado.
- Release: Play internal track, AAB firmado con clave autorizada, Data Safety/política revisadas, prueba de compra y restauración en dispositivo físico.
- Pro Sync futuro: pruebas de sync concurrente, borrado de cuenta y respaldos, restauración, cifrado, aislamiento de usuarios y recuperación tras caída.
