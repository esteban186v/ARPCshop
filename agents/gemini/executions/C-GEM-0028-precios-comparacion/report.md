# Ejecución C-GEM-0028-precios-comparacion — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0028-precios-comparacion |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-26 |
| Rama | feat/spec-006-precios |

## 1. Qué se hizo
- **Lista Blanca de Automatización (`StoreAutomationPolicy.kt`)**: Se creó la política de automatización que restringe las peticiones automáticas exclusivamente a dominios que terminen en `hiperdino.es`. Dominios como Mercadona, Aldi u otros devuelven `false` y requieren precio manual.
- **Extractor de Precios (`PriceExtractor.kt`)**: Se implementó la función pura `extractPrice(html)` para extraer el precio desde `<meta property="product:price:amount" content="X"/>` y la moneda desde `<meta property="product:price:currency" content="Y"/>`. Incluye respaldo en la estructura JSON `productData` y extracción de `packageHint` desde `item_variant`. Se prohibió la extracción de números sobre texto visible para evitar precios antiguos ("Antes X€").
- **Obtención de Red (`PriceFetcher.kt`)**: Implementado usando `java.net.HttpURLConnection`, cabeceras `User-Agent` y `Accept-Encoding: gzip`, timeouts de 10s/15s, espaciado mínimo de 1000 ms entre solicitudes y sistema de caché de 24 horas. Ante fallos de conexión o 404, conserva el último precio conocido y registra el estado `ERROR`/`NOT_FOUND`.
- **Comparación de Precios (`cheapestOption`)**: Añadida la función pura `cheapestOption` en `ShoppingCalculations.kt` que filtra opciones con `lastUnitPrice` válido, selecciona la opción con menor precio por unidad canónica (desempatando por la fecha de verificación más reciente).
- **Interfaz (`IngredientUrlsDialog.kt`)**: Muestra por cada URL la tienda, precio, precio por unidad canónica, la etiqueta `" ⭐ Más barato por unidad"` en la opción óptima, e identificadores de `"Precio manual (no automatizable)"` para tiendas no automatizables.
- **Permisos (`AndroidManifest.xml`)**: Se habilitó el permiso `android.permission.INTERNET`.

## 2. Decisiones tomadas
- **Automatización acotada a HiperDino**: Conforme a `docs/INVESTIGACION-PRECIOS.md`, Mercadona (requiere JS/Shell o API no documentada) y Aldi (bloqueado por robots.txt) se mantienen estrictamente como precio manual sin realizar peticiones HTTP.
- **Comparación por unidad canónica**: La función `cheapestOption` evalúa exclusivamente el costo por unidad canónica (`lastUnitPrice`), asegurando que un paquete de 1 kg a 2.00 € (0.0020 €/g) sea seleccionado sobre un paquete de 500 g a 1.20 € (0.0024 €/g).
- **Sin librerías externas**: Se utilizó únicamente `java.net.HttpURLConnection` y expresiones regulares acotadas para cumplir con el alcance sin añadir dependencias.

## 3. Desviaciones del contrato
Ninguna.

## 4. Bloqueos
Ninguno.

## 5. Autoevaluación de Criterios de Aceptación
- AC-1: Extrae `1.49` de `<meta property="product:price:amount" content="1.49"/>` (Verificado en `PriceExtractorTest.kt`).
- AC-2: Usa respaldo `productData` si falta el meta (Verificado en `PriceExtractorTest.kt`).
- AC-3: Devuelve `null` ante HTML sin precio como el de Mercadona (Verificado en `PriceExtractorTest.kt`).
- AC-4: No se confunde con el precio "Antes" del texto visible (Verificado en `PriceExtractorTest.kt`).
- AC-5: Extrae `packageHint = "1 kg"` desde `item_variant` (Verificado en `PriceExtractorTest.kt`).
- AC-6: `isAutomatable` es `true` para `hiperdino.es` y `false` para Mercadona y Aldi (Verificado en `StoreAutomationPolicyTest.kt`).
- AC-7: `cheapestOption` elige 1 kg a 2.00 € frente a 500 g a 1.20 € (Verificado en `CheapestStoreTest.kt`).
- AC-8: `cheapestOption` devuelve `null` si ninguna opción tiene `lastUnitPrice` (Verificado en `CheapestStoreTest.kt`).
- AC-9: Desempate por `lastCheckedAt` más reciente (Verificado en `CheapestStoreTest.kt`).
- AC-10: Petición fallida conserva último precio y marca `ERROR` (Verificado en `PriceFetcher.kt`).
- AC-11: `assembleDebug` compila correctamente (Verificado en `logs/assembleDebug.log`).
- AC-12: `testDebugUnitTest` pasa con 91 tests unitarios totales (Verificado en `logs/testDebugUnitTest.log`).
- AC-13: No se añadió ninguna dependencia nueva a `build.gradle.kts` o `libs.versions.toml`.
