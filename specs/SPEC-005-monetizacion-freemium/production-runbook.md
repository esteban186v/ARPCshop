# SPEC-005 · Runbook paso a paso de producción

**Estado:** Borrador · La publicación requiere aceptación humana final.  
Este runbook es secuencial. Cada gate bloquea los pasos dependientes cuando no se cumple.

## Gate 0 · Identidad y canal

1. Confirmar si el paquete `com.arpc.shop` ya fue distribuido por Google Play o por APK privado. No crear un paquete nuevo para evitar un conflicto de firma.
2. En Play Console revisar la ficha existente, propietario, estado, track, último `versionCode`, huella del certificado de Play y países disponibles.
3. Decidir canales de salida: Google Play (AAB) y/o distribución privada (APK). Definir si serán compatibles para actualizaciones; las claves distintas impiden instalar una sobre otra.
4. Confirmar tipo/fecha de creación de la cuenta Play. Si es cuenta personal creada después del 13/11/2023, planificar closed test con al menos 12 testers que permanezcan opt-in 14 días consecutivos antes de pedir acceso a producción. Para otros tipos de cuenta comprobar requisitos en Play Console.
5. Resultado requerido: documento breve con package, canal, track, versión actual y certificado esperado. Si el historial de firma no está confirmado, parar y no entregar APK como actualización.

## Gate 1 · Aprobar producto y precio

6. Aprobar `requirements.md` y `design.md` de esta SPEC.
7. Confirmar el corte Free/Pro Local: gratuito conserva recetas ilimitadas, planner básico, lista e inventario; Pro Local es una compra única y solo suma exportación, lote e informes locales.
8. Resolver formatos de export/import, si las plantillas existentes cambian de cuota y cómo se registra gasto real. No ocultar plantillas o datos existentes.
9. Aprobar precio inicial y precios por país en Play Console. El USD 24.99 de este documento es hipótesis.
10. Emitir contratos por tarea en `tasks.md`, implementar y aceptar cada contrato con `review.md`.

## Gate 2 · Preparar cumplimiento y ficha

11. Publicar una política de privacidad específica de ARPCshop en URL pública HTTPS no geobloqueada; añadir acceso desde Ajustes o una sección visible de la app. Explicar almacenamiento local, Billing/Play, tratamiento de analítica si se activa, terceros, retención y contacto.
12. Revisar todas las dependencias/SDKs del AAB final. Completar Data Safety con el flujo real; aunque no se recopilen datos propios, Play exige formulario y enlace de política.
13. Completar en Play Console: clasificación de contenido, audiencia/niños, declaraciones de anuncios (no contiene si no se integra Ads), acceso a la app, seguridad de datos, contacto y ficha comercial.
14. Mantener sin SDK de anuncios ni analítica en Pro Local salvo contrato aprobado; no declarar en ficha una función todavía no entregada.
15. Para Billing, crear producto no consumible con ID estable, descripción y precio por territorio. Confirmar cuenta de pagos/merchant, fiscalidad y cuenta de cobro. No poner claves de firma ni tokens en Git.

## Gate 3 · Build reproducible y pruebas

16. Revisar `applicationId`, `minSdk`, `targetSdk`, `versionName`, `versionCode` y esquema Room. Subir `versionCode` al siguiente valor admitido por el track y no reutilizarlo.
17. Verificar el target API vigente justo antes de enviar. Para nuevas apps/actualizaciones, la política consultada exige API 36 o superior desde el 31/08/2026; el módulo actual declara target 36. Reconfirmar en Play Console el día de envío.
18. Ejecutar desde la raíz:

    ```powershell
    .\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease :app:bundleRelease
    .\gradlew.bat :app:connectedDebugAndroidTest
    ```

19. Revisar cada fallo y advertencia Lint; guardar reportes y resultado de `connectedDebugAndroidTest`. Probar manualmente instalación limpia y actualización sobre datos existentes en teléfono físico.
20. Validar API mínima soportada, Android actual, orientación/rotación, tema, TalkBack, texto ampliado, modo avión, importación local y persistencia después de reiniciar.
21. Para Billing: probar compra aprobada, cancelada, pendiente, restore, reinstalación, reembolso/revocación y pérdida de red usando licencia/test track; no probar compras reales.
22. Revisar permiso final/manifest merger. Si se agrega Billing, enlaces o SDK de métricas, comparar el permiso y Data Safety resultantes con la política aprobada.

## Gate 4 · Firma y artefactos

23. Preparar Play App Signing y una upload key protegida por el dueño de la cuenta. La clave de subida y contraseñas quedan fuera del repositorio y se guardan en gestor seguro.
24. Generar AAB firmado con la upload key autorizada. Un APK `app-release-unsigned.apk` no es entregable de producción.
25. Verificar AAB/APK, certificado y hashes con herramientas del SDK/JDK/bundletool:

    ```powershell
    apksigner verify --verbose --print-certs $apk
    jarsigner -verify -verbose -certs $aab
    java -jar $bundletool validate --bundle=$aab
    Get-FileHash -Algorithm SHA256 $apk,$aab
    ```

26. Comparar huella con Play App Signing/upload key según corresponda. Para APK privado, verificar la misma clave que firma la instalación previa.
27. Archivar AAB/APK, hashes, firma, reportes de tests/Lint, commit/tag, SDK/JDK y notas de versión. Si firma o package no coinciden, detener publicación.

## Gate 5 · Pruebas en Play

28. Subir AAB a Internal testing. Instalar desde Play, no solo por ADB. Revisar Pre-launch Report, crashes, ANR, accesibilidad, compatibilidad de páginas de memoria de 16 KB y errores de Billing.
29. Enviar a Closed testing. Si aplica el requisito de cuenta personal, mantener al menos 12 testers opt-in durante 14 días consecutivos y responder el formulario de acceso a producción.
30. Recoger reportes de testers, corregir bloqueadores y repetir build/track con `versionCode` nuevo.
31. Gate de salida: cero crash/ANR bloqueador, pruebas y restauración aprobadas, política/ficha/entitlements revisados y firma correcta.

## Gate 6 · Producción inicial

32. Elegir países/territorios y monedas de lanzamiento. Iniciar con los mercados cuyo soporte, precio, idioma, fiscalidad y política estén revisados.
33. Revisar resumen de cambios, permisos, AAB, fichas, precio y políticas en Publishing overview; resolver todos los errores de Play.
34. Para una primera publicación, Play no ofrece rollout porcentual escalonado; usar closed testing y, si conviene, un conjunto limitado de países como control de alcance inicial. El staged rollout porcentual está disponible para actualizaciones posteriores.
35. Solicitar revisión/publicar solo con aceptación humana final. Guardar release ID, fecha, países, versión y enlace de Play Console.

## Gate 7 · Medición y afiliación

36. Durante los primeros 30 días establecer línea base con Play Console: instalaciones, adquisición, usuarios activos agregados disponibles, compras, reembolsos, fallos y valor neto.
37. No instalar un SDK solo para obtener métricas de uso sin justificar finalidad, datos, retención, consentimiento y actualización de privacidad/Data Safety.
38. Para cada afiliado, verificar programa vigente y permiso explícito para apps Android, país, deep links, atribución, disclosure, tasas y política de catálogo. Guardar evidencia y fecha de revisión.
39. Activar una tienda a la vez con feature flag/configuración, etiqueta visible “Enlace afiliado” y fallback no patrocinado. No hacer scraping. Si cambian las condiciones o el programa cierra, apagar el proveedor sin bloquear Compras.

## Gate 8 · Pro Sync futuro (no se ejecuta en este release)

40. Abrir SPEC y Gate independientes con servicio, coste/usuario, arquitectura, autenticación, DPA/proveedores, región, threat model, backup, export, borrado verificable, retención, incidentes, soporte y salida del proveedor.
41. Implementar sync y pruebas de aislamiento, conflictos, borrado y restauración antes de crear productos mensuales/anuales.
42. Revisar valor recurrente, cancelación, cobro fallido, restore, política de privacidad, Data Safety y obligaciones por país; publicar solo tras prueba cerrada y aprobación de lanzamiento.

## Seguimiento y reversión

- Revisar a diario durante la primera semana crashes, ANR, reseñas, errores de compra y soporte; revisar semanalmente durante el primer mes.
- Para actualizaciones posteriores usar staged rollout y ampliar solo si no aumentan fallos; parar el rollout ante regresión grave.
- La primera versión no siempre se puede “rollback” como una actualización normal. Mantener plan de corrección con `versionCode` nuevo y documentación de datos/migración.
- Ante incidente de privacidad, cobro o pérdida de datos: detener la feature/afiliado afectado, conservar evidencia, seguir el plan de respuesta y avisar según obligaciones aplicables.

## Bloqueadores conocidos al redactar este runbook

- El último AAB local observado fue unsigned; falta confirmar/usar la clave de subida autorizada.
- La app no tiene todavía política de privacidad accesible desde la UI ni declaración Play comprobada.
- `versionCode = 1`: solo vale si no existe una versión anterior con código igual o mayor para el mismo paquete.
- Pro Local Billing, exportación Pro y afiliación aún no están implementados.
- Pro Sync permanece fuera de alcance y no se debe anunciar como disponible.
