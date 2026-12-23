# SPEC-005 · Monetización Freemium · Requirements

**BORRADOR · Pendiente de Gate Humano 1.** Los precios son hipótesis para validar, no precios aprobados.

## 1. Problema y objetivo

ARPCshop ofrece recetas, planificación, compras e inventario local. Se necesita financiar su mantenimiento con ingresos pequeños y sostenibles sin quitar utilidad a la versión gratuita, sin añadir costes de nube antes de tener demanda y sin depender de scraping o anuncios invasivos.

La primera entrega monetizable será **Pro Local como producto de pago único**. Medición/afiliación y Pro Sync son fases posteriores, cada una condicionada por evidencia y aprobación propia.

## 2. Contexto y límites

- Aplicación Android Compose, Room y funcionamiento local/offline-first.
- La compilación Release actual no cuenta con firma de distribución autorizada.
- No se ha integrado Google Play Billing, SDK de analítica, AdMob, cuenta de usuario ni backend.
- La app registra observaciones manuales de precios; estas no equivalen a gasto efectivamente pagado.
- El código actual no implementa scraping. Esta SPEC no autoriza scraping.
- Se conserva la utilidad gratuita y no se cambia el identificador de aplicación ni el esquema Room sin migración probada.

## 3. Historias de usuario

- HU-1. Como usuario gratuito quiero crear recetas, planificar semanas y usar compras e inventario sin pagar por las tareas domésticas esenciales.
- HU-2. Como usuario Pro Local quiero comprar una vez herramientas de exportación, administración por lote e informes que funcionen sin una cuenta ni nube.
- HU-3. Como comprador quiero ver precio total, alcance, carácter de pago único y restauración de mi compra antes de confirmar.
- HU-4. Como responsable del producto quiero medir instalación, uso agregado, conversión y cancelaciones con datos mínimos y declaraciones coherentes.
- HU-5. Como usuario quiero abrir enlaces de compra claramente identificados como afiliados solo cuando exista una colaboración válida en mi región.
- HU-6. Como usuario Pro Sync quiero sincronizar entre dispositivos y poder exportar o borrar mis datos, con condiciones claras de almacenamiento y retención.

## 4. Criterios de aceptación (EARS)

- AC-1 (ubicuo): THE SYSTEM SHALL mantener gratis la creación y gestión de recetas, la planificación semanal básica, la lista de compras y el inventario básico; el flujo esencial no dependerá de compra, publicidad ni conexión.
- AC-2 (compatibilidad): THE SYSTEM SHALL conservar los datos, recetas, menús y plantillas existentes durante la incorporación de Billing; no se borrará ni ocultará contenido que ya posea el usuario.
- AC-3 (Pro Local): WHERE Pro Local is available THE SYSTEM SHALL ofrecer exportación de listas a PDF y CSV/XLSX, importación/exportación por lote de recetas y menús, y herramientas de consulta histórica local.
- AC-4 (pago único): WHEN el usuario compra Pro Local THE SYSTEM SHALL usar un producto no consumible de Google Play Billing, mostrar el precio y confirmar el beneficio de pago único sin renovación.
- AC-5 (restauración): WHEN la app se reinstala o abre en otro dispositivo con la misma cuenta Play THE SYSTEM SHALL consultar la compra y restaurar el entitlement sin cobrar de nuevo.
- AC-6 (fallo de pago): IF Play Billing está sin conexión, devuelve error, se cancela o no confirma la compra THEN THE SYSTEM SHALL conservar el modo gratuito y no conceder entitlement no confirmado.
- AC-7 (integridad): THE SYSTEM SHALL reconocer devoluciones/revocaciones cuando Billing las informe y dejar de ofrecer el entitlement correspondiente de forma coherente, sin borrar datos locales del usuario.
- AC-8 (reportes): THE SYSTEM SHALL diferenciar gasto real registrado de precios observados y estimaciones; nunca presentará una observación manual como compra pagada.
- AC-9 (uso agregado): WHEN se habilite una medición de uso THE SYSTEM SHALL recoger solo eventos documentados para instalación/activación, uso de funciones Pro, compra y cancelación, sin recetas, ingredientes, menús, precios ni identificadores persistentes de dispositivo.
- AC-10 (privacidad): WHEN se añada Billing, medición, afiliación, anuncios o nube THE SYSTEM SHALL actualizar política de privacidad, declaraciones de Play y avisos antes de activar la función; el usuario tendrá los controles de consentimiento aplicables.
- AC-11 (afiliación): WHERE una fuente aprobada esté disponible en el país seleccionado THE SYSTEM SHALL abrir el enlace oficial afiliado del producto/tienda y etiquetarlo de forma visible como patrocinado o afiliado.
- AC-12 (fuente permitida): IF los términos del proveedor no autorizan explícitamente apps móviles, enlazado desde app, territorio y formato de tracking THEN THE SYSTEM SHALL dejar esa fuente desactivada.
- AC-13 (neutralidad): THE SYSTEM SHALL separar resultados patrocinados de precios manuales y fuentes no patrocinadas, mostrar tienda y fecha, y no fabricar precios, disponibilidad ni comisiones.
- AC-14 (Pro Sync): WHERE se apruebe e implemente Pro Sync THE SYSTEM SHALL ofrecer renovación mensual/anual con valor continuado, precio total, ciclo, renovación, cancelación, restauración y soporte claramente visibles.
- AC-15 (nube): BEFORE Pro Sync stores user data remotely THE SYSTEM SHALL implementar exportación, solicitud de borrado, borrado verificable, retención definida, controles de acceso, cifrado en tránsito y reposo y plan de incidentes.
- AC-16 (separación de fases): THE SYSTEM SHALL mantener Pro Sync, almacenamiento remoto y sincronización desactivados hasta aprobar contrato de servicio, evaluación de privacidad/seguridad y pruebas de restauración/borrado.
- AC-17 (informes): THE SYSTEM SHALL ofrecer informes Pro calculados desde compras o movimientos realmente registrados; las compras planificadas y listas no compradas no sumarán gasto real.
- AC-18 (degradación segura): IF un proveedor de afiliación o Billing no está disponible THEN THE SYSTEM SHALL mantener lista, recetas e inventario funcionales y explicar el fallo sin bloquear la app.

## 5. Fuera de alcance

- Publicar o firmar binarios, crear una cuenta de desarrollador o registrar claves de firma.
- Suscripción Pro Sync, backend, cuentas de familia, restauración remota o integración de proveedor cloud en la fase Pro Local.
- Scraping, catálogos de precios, comparación automatizada o contenido patrocinado sin autorización contractual por región.
- AdMob, banners, anuncios recompensados, interstitials y SDK publicitario.
- B2B para nutricionistas, datos de pacientes, recomendaciones clínicas o perfiles de salud.
- Cobro por bienes físicos dentro de Billing; la compra de supermercado permanece fuera de la app y del alcance Pro Local.

## 6. Supuestos y decisiones pendientes

- Hipótesis iniciales, no aprobadas: Pro Sync USD 1.99/mes o USD 14.99/año; Pro Local USD 24.99 pago único. La consola debe localizar precios e impuestos por territorio.
- Confirmar qué formatos de lote se soportarán (CSV/XLSX/JSON/ZIP) y qué partes del esquema se exportan.
- Definir si gasto real se registra al marcar un artículo comprado o mediante una transacción con precio pagado, moneda, tienda y fecha. AC-8 exige que la UI distinga claramente ambos.
- Determinar elegibilidad de Google Play Billing y programas de tarifas según cuenta y país.
- No introducir límite de plantillas que oculte datos existentes; cualquier cuota gratuita requiere aprobación y migración de UX.
- “Instalaciones” y métricas de ficha se obtendrán primero de Play Console. Analítica dentro de app se mantiene apagada hasta definir finalidad, minimización, política y consentimiento.
- Afiliación requiere comprobación individual por país/proveedor; los porcentajes publicados son variables y no se presuponen.
- La medición de cancelaciones solo aplica a suscripciones; Pro Local no tiene cancelación recurrente.
