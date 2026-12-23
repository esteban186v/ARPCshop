# SPEC-003 — Compras Inteligentes y Stock · Requirements

## 1. Problema / objetivo

Cerrar el ciclo del sistema: convertir la planificación de menús en una lista de compras
que refleje el stock real, respete un mínimo por ingrediente, y recomiende la tienda más
económica comparando precios por unidad.

## 2. Contexto

- App personal, offline-first, costo 0. Stack cerrado: Kotlin, Compose, Material 3, Room, Koin.
- Depende de SPEC-001 (recetas, ingredientes) y SPEC-002 (menús, preparaciones).
- El usuario provee URLs exactas de producto por ingrediente y tienda. No se scrapean catálogos.
- Los precios requieren red. El resto de la app funciona offline.

## 3. Historias de usuario

### Stock
- HU-1: Como usuario quiero ver el stock actual de cada ingrediente para saber qué tengo.
- HU-2: Como usuario quiero definir un límite inferior (stock mínimo) por ingrediente.
- HU-3: Como usuario quiero que el mínimo pueda prellenarse con el total necesario del mes.
- HU-4: Como usuario quiero ajustar el stock manualmente cuando corrijo un error.
- HU-5: Como usuario quiero ver el historial de movimientos de stock para entender por qué cambió.

### Unidades
- HU-6: Como usuario quiero que cada ingrediente tenga una unidad canónica (g, ml, unidad)
  para que las cantidades se puedan sumar entre recetas.
- HU-7: Como usuario quiero que la app convierta unidades comunes (kg→g, l→ml) automáticamente.
- HU-8: Como usuario quiero definir conversiones propias (1 cebolla = 150 g) cuando la
  conversión no es universal.

### Tiendas y precios
- HU-9: Como usuario quiero gestionar tiendas con nombre y URL base.
- HU-10: Como usuario quiero asociar a cada ingrediente una o varias URLs de producto,
  una por tienda, indicando el tamaño del paquete.
- HU-11: Como usuario quiero que la app obtenga el precio de cada URL.
- HU-12: Como usuario quiero ver qué tienda es más económica por unidad, no por paquete.
- HU-13: Como usuario quiero saber cuándo una URL falló para poder actualizarla.

### Lista de compras
- HU-14: Como usuario quiero generar la lista de compras del período mostrando necesidad
  planificada, stock actual, mínimo y cantidad a comprar.
- HU-15: Como usuario quiero marcar ítems como comprados y que el stock aumente.
- HU-16: Como usuario quiero editar la cantidad a comprar antes de ir al supermercado.
- HU-17: Como usuario quiero ver el coste estimado de la lista en la tienda recomendada.

### Integración con el planificador
- HU-18: Como usuario quiero que al confirmar una preparación se descuente el stock
  de los ingredientes usados.

## 4. Criterios de aceptación (formato EARS)

### Unidades
- AC-1 (ubicuo): THE SYSTEM SHALL asignar a cada ingrediente una unidad canónica
  perteneciente a una familia (masa, volumen, contable).
- AC-2 (evento): WHEN se agregan cantidades de un mismo ingrediente expresadas en unidades
  distintas de la misma familia, THE SYSTEM SHALL convertirlas a la unidad canónica antes de sumar.
- AC-3 (fallo): IF no existe conversión entre dos unidades, THEN THE SYSTEM SHALL reportar
  el conflicto y NO sumar cantidades incompatibles.
- AC-4 (evento): WHEN el usuario define una conversión específica de un ingrediente,
  THE SYSTEM SHALL priorizarla sobre la conversión universal.

### Stock
- AC-5 (ubicuo): THE SYSTEM SHALL mantener un único valor de stock actual por ingrediente,
  independiente del mes.
- AC-6 (evento): WHEN el usuario edita el stock o el mínimo, THE SYSTEM SHALL registrar
  un movimiento en el ledger con motivo AJUSTE.
- AC-7 (evento): WHEN el usuario solicita prellenar el mínimo, THE SYSTEM SHALL calcular
  la necesidad del período desde los menús y proponerla como valor editable.
- AC-8 (ubicuo): THE SYSTEM SHALL permitir consultar el historial de movimientos por ingrediente.
- AC-9 (fallo): IF un movimiento dejara el stock negativo, THEN THE SYSTEM SHALL advertir
  y registrar el valor real sin bloquear la operación.

### Tiendas y URLs
- AC-10 (evento): WHEN el usuario crea una tienda con nombre y URL base, THE SYSTEM SHALL guardarla.
- AC-11 (evento): WHEN el usuario asocia una URL de producto a un ingrediente y tienda,
  THE SYSTEM SHALL exigir tamaño de paquete y unidad.
- AC-12 (fallo): IF falta el tamaño de paquete, THEN THE SYSTEM SHALL impedir guardar
  y explicar que sin él no se puede comparar por unidad.

### Precios
- AC-13 (evento): WHEN el usuario solicita actualizar precios, THE SYSTEM SHALL obtener
  el precio de cada URL y calcular precio por unidad canónica.
- AC-14 (evento): WHEN una URL responde con error o no se encuentra precio, THE SYSTEM SHALL
  marcar lastStatus y lastError, conservando el último precio conocido.
- AC-15 (ubicuo): THE SYSTEM SHALL comparar tiendas por precio por unidad canónica,
  nunca por precio de paquete.
- AC-16 (evento): WHEN se muestran recomendaciones, THE SYSTEM SHALL indicar la tienda
  más económica por ingrediente y el coste de la cantidad a comprar.
- AC-17 (ubicuo): THE SYSTEM SHALL espaciar las peticiones y respetar robots.txt.

### Lista de compras
- AC-18 (evento): WHEN el usuario genera la lista de un período, THE SYSTEM SHALL calcular
  por ingrediente: toBuy = max(0, max(needed, min) − current).
- AC-19 (ubicuo): THE SYSTEM SHALL mostrar necesidad, stock actual, mínimo y a comprar
  en cada ítem, con snapshots del momento de generación.
- AC-20 (evento): WHEN el usuario marca un ítem como comprado, THE SYSTEM SHALL sumar
  la cantidad al stock y registrar movimiento COMPRA.
- AC-21 (evento): WHEN el usuario edita la cantidad a comprar, THE SYSTEM SHALL recalcular
  el coste estimado sin alterar la necesidad planificada.
- AC-22 (evento): WHEN se regenera la lista, THE SYSTEM SHALL advertir que se perderán
  ediciones manuales antes de sobrescribir.

### Integración
- AC-23 (evento): WHEN el usuario confirma una preparación, THE SYSTEM SHALL descontar
  del stock los ingredientes de la receta, convertidos a unidad canónica, y registrar
  movimiento PREPARACION.
- AC-24 (evento): WHEN el usuario desmarca una preparación, THE SYSTEM SHALL revertir
  el descuento con un movimiento compensatorio.

## 5. Fuera de alcance
- Scraping de catálogos completos o búsqueda de productos por nombre.
- OCR de tickets o folletos.
- Notificaciones push o recordatorios.
- Compartir listas o multiusuario.
- Sincronización en nube.
- Compra online o integración con carritos de supermercado.
- Histórico de precios y alertas de oferta (v2).

## 6. Supuestos, decisiones y riesgos

### Supuestos
- El usuario provee URLs exactas de producto; no hay búsqueda automática.
- Los precios son informativos, no vinculares.
- Red disponible solo para actualizar precios; el resto opera offline.
- Una URL por tienda y formato de paquete; se admiten varias por ingrediente.

### Decisiones cerradas
- D-U: unidad canónica por ingrediente + tabla de conversiones (universal y específica).
- D-P: comparación por precio por unidad canónica, nunca por paquete.
- D-S: stock como valor único actual, sin partición mensual, con ledger de movimientos.
- D-L: la lista de compras se persiste con snapshots y admite edición y marcado.

### Riesgos
| Riesgo | Impacto | Mitigación |
|---|---|---|
| El HTML de una tienda cambia y el precio no se extrae | Medio | lastStatus + lastError visibles; el usuario actualiza la URL |
| URLs con contenido dinámico (JS) sin precio en el HTML | Alto | Investigación previa (Claude). Fallback: precio manual |
| Cantidades de SPEC-001 en texto libre no convertibles | Alto | Migración asistida + reporte de conflictos, nunca suma silenciosa |
| Paquetes sin tamaño declarado | Medio | Campo obligatorio (AC-12) |
| Descuento de stock duplicado al reconfirmar | Medio | Ledger idempotente por refId |
| ToS o robots.txt de una tienda prohíbe el acceso | Medio | Respetar robots.txt; si está prohibido, precio manual |