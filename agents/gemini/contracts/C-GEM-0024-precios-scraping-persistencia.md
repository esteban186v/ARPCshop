# C-GEM-0024-precios-scraping-persistencia ? Precios y almacenamiento de compras

SPEC-004 ? Rework de T-006, T-007 y T-008 ? EMITIDO ? 2026-12-20

## Ejecutor
Gemini en Android Studio, usando el checkout de feat/spec-003-produccion.

## Estado previo revisado
C-GEM-0018 y C-GEM-0019 reportan pantallas de lista e inventario, pero el c?digo visible usa ShoppingViewModel y estado local en InventoryScreen. C-GEM-0020 no tiene informe de ejecuci?n en su carpeta. No se encontraron entidades Store, StoreSource, ProductSource ni PriceObservation. No afirmar persistencia ni scraping hasta demostrarlo.

## Tareas solicitadas
1. Auditar Room, repositorios, UI y migraciones existentes para compras e inventario.
2. Persistir listas, items, cantidades, unidades, compras marcadas, stock inicial y ajustes con fecha e historial. Todas las rutas de actualizaci?n deben sobrevivir al cierre forzado y al reinicio.
3. A?adir configuraci?n de regi?n y tiendas; asociar URL por producto o tienda. Validar URL http/https. Mostrar precio con origen y fecha. Abrir la URL desde la fila. Permitir correcci?n manual, guardar el historial y no reemplazarla silenciosamente.
4. Si no existe un conector compatible para un sitio, preservar su enlace y ofrecer captura manual. No crear scraping gen?rico inseguro ni fingir resultados.
5. Crear pruebas Room de persistencia, reversi?n, correcci?n de precio y reinicio; fixtures para todo conector implementado. A?adir UI tests de estados y enlaces.
6. No tocar firmas o claves. No integrar en main.

## Regla de dependencias
Usar los contratos de navegaci?n, lista e inventario ya ejecutados. Evitar rehacer UI si basta conectarla al repositorio. Antes de editar, entregar inventario de archivos y migraci?n propuesta en report.md y continuar en esta misma ejecuci?n.

## Comandos repetibles
Ejecutar una vez al inicio y una vez al terminar, guardar salida completa en logs:
- .\gradlew.bat :app:testDebugUnitTest --rerun-tasks --console=plain
- .\gradlew.bat :app:connectedDebugAndroidTest --console=plain cuando haya emulador
- .\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease :app:bundleRelease --console=plain

## Entrega obligatoria
agents/gemini/executions/C-GEM-0024-precios-scraping-persistencia/report.md, diff.patch, logs. Incluir tests y clases con conteos literales, migraci?n probada desde v4, limitaciones por tienda, fuente/fecha de cada precio, hash de APK/AAB. No editar review.md ni agents/STATUS.md. Si no hay fuente compatible, entregar enlaces y correcci?n manual persistente y documentar el scraping pendiente.
