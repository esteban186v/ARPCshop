# SPEC-005 · Go-to-market, métricas y gates

**Borrador de operación.** Las metas numéricas se fijarán después de obtener una línea base de 30 días; no se presuponen conversiones ni ingresos.

## Fase A · Pro Local

### Oferta

- Gratis: recetas ilimitadas, planner semanal básico, lista, stock y registro manual que ya existen. No se retira información guardada.
- Pro Local (una vez): exportación PDF/CSV/XLSX, importación/exportación masiva, herramientas de plantillas y reportes históricos locales.
- Precio hipótesis: USD 24.99 único. Se configura precio localizado en Play Console; no es suscripción, no se renueva.
- Se conserva acceso a datos al perder entitlement, devolver compra o cambiar de dispositivo; las funciones Pro de edición/exportación se rigen por la compra, la lectura y el borrado de datos siguen disponibles.

### Métricas y definición

- **Instalaciones/visitas:** reportes agregados de Play Console, separando país, ficha y periodo.
- **Activación:** instalación que crea primera receta o primer menú si Play Console no ofrece el evento; solo instrumentar evento propio tras aprobar privacidad.
- **Uso:** usuarios activos y frecuencia de recetas/planner/compras, sin capturar nombres, ingredientes o precios.
- **Conversión Pro Local:** compras confirmadas / instalaciones elegibles del cohorte y periodo; no contar `pending` ni intentos cancelados como ventas.
- **Reembolsos/revocaciones:** compras revocadas o reembolsadas / compras confirmadas.
- **Economía neta:** ingresos recibidos menos tarifa Play aplicable, impuestos, reembolsos, cambio y soporte. Ver condiciones reales en la cuenta antes de fijar margen.
- **Retención:** usuarios activos por cohorte cuando haya medición lícita y suficiente; si no, usar métricas agregadas de plataforma.

## Fase B · Afiliación controlada

Antes de habilitar una tienda, registrar evidencia de:

1. Países/ciudades donde el programa está activo y elegibilidad del operador.
2. Aceptación explícita de app Android como canal de tráfico y permiso de enlaces profundos/redirects.
3. Política de datos del catálogo, tracking, cookies/IDs, ventana de atribución, devoluciones y disclosure.
4. Tasa/comisión vigente, importe que califica, requisitos de pago y excepciones.
5. Contacto y fecha de revisión; revisión periódica antes de mantener enlaces activos.

Medir clics salientes y conversiones agregadas que el proveedor reporte. No registrar ingrediente/usuario en sub-ID. Mostrar la etiqueta “Enlace afiliado” junto al comercio y mantener acceso a precio manual/no patrocinado.

## Fase C · Pro Sync

- Entrada solo con usuarios que pidan sync y estimación de costes respaldada por proveedor.
- Establecer cuota máxima de coste por usuario, uptime, backup/restauración, soporte, retención y procedimiento de borrado antes de publicar precio.
- Hipótesis: USD 1.99/mes o USD 14.99/año. Explicar renovación automática, ciclo, cancelación y valor continuo. Pro Sync no tendrá precio “de por vida” mientras incluya almacenamiento remoto.
- Indicadores: prueba→pago, renovación 1/3/12 meses, cancelación voluntaria, cobro fallido, coste nube por usuario activo, soporte por usuario y tasa de restauración correcta.

## Regla de continuación

No expandir una fase solo por instalaciones o clics. La fase continúa si conversión, retención, margen neto, soporte y privacidad son aceptables juntos. Si la afiliación no produce valor neto, se apaga sin afectar la lista. Si Pro Sync no cubre costes y soporte con margen, no se lanza.
