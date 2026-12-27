# Contrato C-GEM-0028 — Obtención de precios y comparación por unidad

| Campo | Valor |
|---|---|
| Spec | SPEC-006-compras-stock-precios |
| Requisitos | R-6, R-7 |
| Agente | Gemini |
| Rama | feat/spec-006-precios |
| Depende de | C-GEM-0027 · docs/INVESTIGACION-PRECIOS.md |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el merge de feat/spec-006-urls. Si no: DETENERSE.
git checkout -b feat/spec-006-precios

## 1. Objetivo
Obtener el precio de las URLs registradas en tiendas automatizables, calcular
el precio por unidad canónica, y avisar qué tienda es más económica por ingrediente.

## 2. Contexto obligatorio
- docs/INVESTIGACION-PRECIOS.md  ← estrategia por tienda, LEER COMPLETO
- core/database/IngredientStoreUrlEntity.kt (ya tiene lastPrice, lastUnitPrice,
  lastCheckedAt, lastStatus, lastError, currency)
- features/compras/ShoppingCalculations.kt (computeUnitPrice ya existe)
- features/compras/IngredientUrlsDialog.kt
- core/repository/ShoppingRepository.kt
- app/src/main/AndroidManifest.xml

## 3. Alcance
### 3.1 Permitido
- core/price/PriceExtractor.kt (nueva, función pura)
- core/price/PriceFetcher.kt (nueva, red)
- core/price/StoreAutomationPolicy.kt (nueva, lista blanca)
- core/repository/ShoppingRepository.kt
- core/di/RepositoryModule.kt (solo bindings)
- features/compras/IngredientUrlsDialog.kt
- features/compras/ShoppingCalculations.kt (solo añadir la comparación)
- app/src/main/AndroidManifest.xml (solo permiso INTERNET)
- app/src/test/.../price/PriceExtractorTest.kt (nuevo)
- app/src/test/.../price/StoreAutomationPolicyTest.kt (nuevo)
- app/src/test/.../compras/CheapestStoreTest.kt (nuevo)

### 3.2 Prohibido
- ShoppingViewModel.kt, ShoppingListScreen.kt, InventoryScreen.kt
- Entidades y AppDatabase (aprobadas; los campos ya existen)
- features/recetario/**, features/planificador/**, features/home/**
- **Nuevas dependencias.** Sin OkHttp, sin Retrofit, sin Jsoup.
  Usar java.net.HttpURLConnection y regex acotada.
- Automatizar Mercadona o Aldi
- Usar el endpoint /api de Mercadona
- Extraer precios del texto visible
- review.md, agents/STATUS.md. Mergear a main.

## 4. Implementación

### A. StoreAutomationPolicy — lista blanca explícita
    internal fun isAutomatable(url: String): Boolean
Solo devuelve true para host que termine en "hiperdino.es" y ruta sin parámetros.
Todo lo demás: false → precio manual. Sin excepciones implícitas.

### B. PriceExtractor — función pura OBLIGATORIA
    internal data class PriceReading(val price: Double, val currency: String,
                                   val packageHint: String?)
    internal fun extractPrice(html: String): PriceReading?
Reglas, en este orden:
1. Buscar <meta property="product:price:amount" content="X"/> → price = X
2. Moneda desde <meta property="product:price:currency" content="Y"/>, "EUR" por defecto
3. Si falta el meta, respaldo: var productData = {...} → campo "price"
4. packageHint desde "item_variant" si está presente, else null
5. Si no hay ninguno, devolver null
   PROHIBIDO buscar números en el texto visible: hay precios "Antes" que confunden.
   Aceptar punto decimal. Rechazar valores <= 0 o no finitos.

### C. PriceFetcher
- java.net.HttpURLConnection, GET, User-Agent "ARPCshop/1.0 (personal price check)"
- Timeouts de conexión y lectura (10 s / 15 s)
- Aceptar gzip
- Comprobar isAutomatable antes de abrir la conexión. Si false: no hacer red.
- Espaciado mínimo de 1000 ms entre peticiones consecutivas
- Caché de 24 h: si lastCheckedAt es más reciente, no repetir salvo refresco forzado
- Al terminar, actualizar en IngredientStoreUrlEntity:
  lastPrice, lastUnitPrice (computeUnitPrice), currency, lastCheckedAt,
  lastStatus = OK | ERROR | NOT_FOUND, lastError
- Si falla: conservar el último precio conocido y registrar el motivo

### D. Comparación — función pura OBLIGATORIA
En ShoppingCalculations.kt añadir:
internal fun cheapestOption(options: List<IngredientStoreUrlEntity>): IngredientStoreUrlEntity?
Reglas:
- Considerar solo opciones con lastUnitPrice != null y > 0
- Devolver la de menor lastUnitPrice
- Empate: la de lastCheckedAt más reciente
- Si ninguna es comparable, devolver null
  **Comparar por lastUnitPrice, nunca por lastPrice.**

### E. IngredientUrlsDialog
- Botón "Actualizar precios" que recorre las URLs del ingrediente
- Por fila: precio, precio por unidad, tienda, y "hace X h" desde lastCheckedAt
- Destacar la opción más económica con etiqueta "Más barato por unidad"
- Si lastStatus = ERROR: mostrar el motivo y permitir edición manual del precio
- Si la tienda no es automatizable: mostrar "Precio manual" y campo editable
- Si lastUnitPrice es null: "No comparable: revisa el tamaño del paquete"

### F. AndroidManifest
Añadir android.permission.INTERNET. Nada más.

## 5. Criterios de aceptación (por CASO)
- [ ] AC-1: existe un test que extrae 1.49 de un fragmento con
  <meta property="product:price:amount" content="1.49"/>
- [ ] AC-2: existe un test que usa el respaldo productData cuando falta el meta
- [ ] AC-3: existe un test que devuelve null ante HTML sin precio
  (usar el shell de Mercadona: "<noscript> You need to enable JavaScript...")
- [ ] AC-4: existe un test que NO se deja engañar por un precio "Antes" en el
  texto visible cuando el meta dice otro valor
- [ ] AC-5: existe un test que verifica packageHint = "1 kg" desde item_variant
- [ ] AC-6: existe un test que verifica isAutomatable true para hiperdino.es
  y false para mercadona.es y aldi.es
- [ ] AC-7: existe un test que verifica que cheapestOption elige 1 kg a 2.00
  frente a 500 g a 1.20 (el paquete barato NO gana)
- [ ] AC-8: existe un test que verifica que cheapestOption devuelve null
  si ninguna opción tiene lastUnitPrice
- [ ] AC-9: existe un test que verifica el desempate por lastCheckedAt
- [ ] AC-10: una petición fallida conserva el último precio y marca ERROR
- [ ] AC-11: assembleDebug compila
- [ ] AC-12: testDebugUnitTest pasa sin reducir el conteo previo (81)
- [ ] AC-13: no se añadió ninguna dependencia nueva

## 6. Verificación obligatoria
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase, pegar la salida literal COMPLETA en el chat:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

Verificar que no hay dependencias nuevas:
git diff main...HEAD -- app/build.gradle.kts gradle/libs.versions.toml

## 7. Entrega
En agents/gemini/executions/C-GEM-0028-precios-comparacion/
- report.md: qué se hizo, decisiones tomadas, desviaciones, bloqueos.
  SIN hashes, SIN lista de archivos, SIN changed-files.txt, SIN diff.patch.
  El auditor lee esos datos del repo.
- logs/assembleDebug.log y logs/testDebugUnitTest.log con Out-File -Encoding utf8
  PROHIBIDO `>` de PowerShell.
  Push de la rama al terminar.

## 8. Reglas
1. No salir del alcance. Solo HiperDino se automatiza.
2. Bloqueo → report.md y DETENERSE. No afirmar resultados no ejecutados.
3. Commits en feat/spec-006-precios. NO tocar main.