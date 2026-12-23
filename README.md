# ARPCshop

ARPCshop es una aplicación Android para organizar la alimentación y las compras del hogar. Reúne recetas y variantes, planificación semanal de menús, lista de compras y control local de inventario. La aplicación está construida con Kotlin y Android/Jetpack; la base de datos local permite trabajar con la información del hogar en el dispositivo.

Este README resume el producto y la ruta propuesta para publicarlo y capitalizarlo. Es una guía de coordinación: **no significa que la aplicación ya esté publicada ni que sus funciones de pago estén implementadas**.

## Qué ofrece el producto

- **Recetario:** crear, consultar y organizar recetas y sus variantes.
- **Planificador:** distribuir recetas en un menú semanal.
- **Compras e inventario:** consolidar ingredientes, registrar precios manualmente, revisar existencias y ajustar stock según las preparaciones.
- **Precios y tiendas:** permitir datos de precios y enlaces de productos cuando estén disponibles; cualquier afiliación comercial debe activarse solo con un programa vigente que autorice expresamente el tráfico desde aplicaciones.
- **Uso local:** la propuesta inicial conserva las funciones esenciales y los datos del usuario en el dispositivo. La sincronización remota no forma parte del primer lanzamiento de monetización.

## Estrategia de capitalización propuesta

La estrategia se divide en fases para mantener útil la versión gratuita, validar demanda y evitar ofrecer servicios recurrentes antes de poder operarlos.

### Fase A: versión gratuita y Pro Local

La versión gratuita mantiene recetas ilimitadas, el planificador semanal básico, lista de compras e inventario básico. Pro Local sería una **compra única no consumible** que añade herramientas locales: exportación de listas e informes, importación/exportación por lotes y funciones avanzadas de plantillas o análisis histórico, según se apruebe y se implemente cada alcance.

El precio de **USD 24.99** es una hipótesis de trabajo, no un precio aprobado. Antes de publicar hay que probar disposición de pago y configurar precios localizados, impuestos y cuenta de cobro en Google Play Console. No se debe anunciar una capacidad hasta que esté implementada y probada.

### Fase B: medir y evaluar afiliación

Durante los primeros 30 días se establece una línea base con los datos agregados de Play Console. Se miden instalaciones, uso disponible, compras confirmadas, reembolsos, fallos y resultado neto. La instrumentación propia requiere revisar previamente privacidad, finalidad, datos recogidos y retención.

La afiliación se evalúa por país y tienda. Antes de activar un enlace se documentan la vigencia del programa, la aceptación explícita de apps Android, las reglas de atribución y enlaces, las comisiones, devoluciones, privacidad y divulgación visible de que el enlace es afiliado. Mantener siempre una alternativa de precio manual y poder desactivar cada comercio.

### Fase C: Pro Sync

La suscripción mensual/anual y la sincronización familiar quedan para una especificación y aprobación separadas. Antes se necesitan arquitectura y costes, autenticación, seguridad, copias y restauración probadas, borrado verificable, retención, soporte, políticas de privacidad y economía unitaria. No ofrecer pago “de por vida” para un servicio que incurra en costes recurrentes de nube.

## Plan de ejecución

1. **Cerrar el Gate 1 de SPEC-005:** aprobar requisitos, diseño, alcance exacto Free/Pro, formatos de exportación, comportamiento de datos al reembolso y precio de prueba.
2. **Emitir contratos de implementación:** dividir Billing, entitlement, exportación/importación e informes en tareas pequeñas con criterios verificables; aceptar cada entrega según el flujo de `specs/README.md`.
3. **Implementar cumplimiento y ficha:** política de privacidad pública HTTPS y accesible en la app; completar Data Safety y las declaraciones de Play a partir de los SDK y flujos reales; preparar ficha, soporte, clasificación y audiencia.
4. **Validar build y datos:** pruebas automatizadas y en dispositivos, migraciones Room, reinstalación/restauración de compra, estado de compra pendiente/cancelada/revocada y acceso a los datos del usuario.
5. **Confirmar la identidad de publicación:** verificar `applicationId`, historial y `versionCode` de Play, canal previo y certificado. Generar artefactos firmados con la clave autorizada y guardar hashes e informes.
6. **Probar mediante Play:** usar Internal testing y luego Closed testing. Confirmar en Play Console los requisitos vigentes de la cuenta; algunas cuentas personales nuevas deben mantener al menos 12 testers durante 14 días consecutivos antes de solicitar acceso a producción.
7. **Publicar la primera versión:** seleccionar territorios con precio, soporte e información revisados. Resolver todos los avisos de Play y obtener la aprobación final antes de solicitar publicación.
8. **Medir y decidir:** recoger la línea base de 30 días y decidir si ampliar Pro Local, probar afiliación aprobada o no continuar una oferta que no cubra costes y soporte.
9. **Diseñar Pro Sync por separado:** iniciar solo cuando existan datos de demanda, costes y políticas operables.

El procedimiento con comandos, gates, responsables y criterios de salida está en [runbook de producción](specs/SPEC-005-monetizacion-freemium/production-runbook.md). Las hipótesis de oferta y medición están en [go-to-market](specs/SPEC-005-monetizacion-freemium/go-to-market.md).

## Estado conocido y bloqueadores

SPEC-005 se encuentra en **borrador y pendiente del Gate Humano 1**. La compra Pro Local, la exportación Pro y la afiliación todavía no están implementadas. Pro Sync está fuera de alcance para el primer release. El runbook registró que el AAB local observado no estaba firmado; hay que verificar de nuevo el artefacto actual y disponer de la clave autorizada antes de distribuirlo. También faltan la verificación de una política de privacidad accesible desde la app y la confirmación del historial de versiones y firma en Play Console.

No subir credenciales, claves de firma ni contraseñas al repositorio. La publicación y las declaraciones regulatorias deben reflejar el producto y los SDK realmente entregados, y confirmarse con las reglas vigentes de Google Play y los mercados elegidos.

## Compilar y validar

Requisitos de desarrollo: Android Studio compatible con el proyecto, JDK admitido por Gradle y Android SDK requerido por el módulo. Confirmar las versiones exactas en Android Studio y los archivos Gradle antes de configurar una máquina nueva.

Desde PowerShell en la raíz:

```powershell
.\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease :app:bundleRelease
.\gradlew.bat :app:connectedDebugAndroidTest
```

La segunda orden requiere un dispositivo o emulador Android conectado. Estos comandos generan artefactos de build; **no los convierten por sí solos en una publicación firmada**. Consultar el runbook antes de preparar artefactos de distribución.

## Mapa de documentación

- [SPEC-005: monetización Freemium](specs/SPEC-005-monetizacion-freemium/README.md)
- [Requisitos de producto](specs/SPEC-005-monetizacion-freemium/requirements.md)
- [Diseño de monetización](specs/SPEC-005-monetizacion-freemium/design.md)
- [Tareas y estado](specs/SPEC-005-monetizacion-freemium/tasks.md)
- [Plan de mercado y métricas](specs/SPEC-005-monetizacion-freemium/go-to-market.md)
- [Runbook detallado de producción](specs/SPEC-005-monetizacion-freemium/production-runbook.md)
- [Guía de distribución Android 1.0](docs/DISTRIBUCION-1.0.md)
- [Índice de especificaciones y método de trabajo](specs/README.md)

