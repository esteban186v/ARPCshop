# SPEC-004 — Navegación, recetario y compras · Design

BORRADOR · Pendiente del Gate Humano 1.

## 1. Enfoque
Compose: navegación, lista y formulario de recetas, detalle, planificador y compras. Room: variantes y catálogo de unidades, más entidades de compra. Navegación conserva destinos por sección. UI presenta listas mensuales, stock, precios con fecha y resumen.

## 2. Modelo de datos
Auditar el esquema Room v4 real. Determinar incremento de versión y migraciones de todas las rutas instaladas antes de implementar. Propuesta: PurchaseList(periodo), PurchaseItem(ingrediente, cantidad, unidad, estado), StockMovement(ingrediente, cantidad, tipo, fecha, referencia opcional), Store y Store(region, nombre), StoreSource(tienda, URL base, conector y estado), ProductSource(ingrediente, tienda opcional, URL), y PriceObservation(ingrediente, tienda opcional, URL, precio, moneda, fecha y m?todo). No guardar totales recalculables. Catálogo de unidades con identificadores y aliases normalizados.

## 3. Contratos internos
La navegación conserva un historial por sección. Comprar y consumir crean movimientos auditables. Compras previstas se generan del menú del mes próximo y nunca cuentan como gasto. Comparaciones solo entre unidades y monedas compatibles. Cada observación scraped guarda el enlace del producto, precio, tienda, moneda y fecha. La tarjeta abre ese enlace en navegador externo. Una corrección manual conserva el valor y fecha anteriores como historial, marca el valor actual como manual y no lo reemplaza con la siguiente consulta automática sin confirmación.

## 4. Decisiones
El destino Compras se implementa con scraping acotado y captura manual de respaldo. Antes de emitir el contrato de scraping se fijan región, tiendas, moneda y fuentes permitidas. No se inventan URLs. Una variante conserva originalRecipeId. Unidades admiten filtrado y selección canónica.

## 5. Riesgos
Conversión de unidades, duplicación de listas, movimientos deshechos, datos de tiendas caducados, enlaces retirados, cambios en páginas y condiciones de acceso. Probar cada transición, mostrar fecha y origen y mantener captura manual disponible.

## 6. Pruebas
Unitarias de navegación, catálogo, variantes y agregación. Pruebas Room de migración, stock, reversión y trazabilidad. UI en Inicio, Recetas, Planificador y Compras. API mínima y reciente, modo avión y accesibilidad manual. Scraping requiere fixtures por tienda, límites de solicitudes y fallo seguro. Verificar apertura del enlace correcto, corrección manual, historial conservado y precedencia de la corrección sobre la siguiente actualización scraped.
