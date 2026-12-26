# Contrato C-GEM-0027 — Registro de URLs por ingrediente y tienda

| Campo | Valor |
|---|---|
| Spec | SPEC-006-compras-stock-precios |
| Requisitos | R-5, R-8 (refuerzo) |
| Agente | Gemini |
| Rama | feat/spec-006-urls |
| Depende de | C-GEM-0026 |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el merge de feat/spec-006-lista-stock. Si no: DETENERSE.
git checkout -b feat/spec-006-urls
Pegar salida FRESCA de git log en report.md. No copiar hashes de entregas previas.

## 1. Objetivo
Que cada ingrediente admita una o varias URLs de producto, una por tienda y formato
de paquete, con tamaño declarado. Sin scraping todavía: solo el registro.

## 2. Contexto obligatorio
- core/database/StoreEntity.kt
- core/database/PriceObservationEntity.kt
- core/database/Ingredient.kt
- core/database/AppDatabase.kt (versión actual)
- core/repository/ShoppingRepository.kt
- features/compras/InventoryScreen.kt

## 3. Alcance
### 3.1 Permitido
- core/database/IngredientStoreUrlEntity.kt (nueva)
- core/database/IngredientStoreUrlDao.kt (nuevo)
- core/database/AppDatabase.kt (v6 → v7 + migración)
- core/repository/ShoppingRepository.kt
- core/di/RepositoryModule.kt y DatabaseModule.kt (solo bindings)
- features/compras/IngredientUrlsDialog.kt (nuevo)
- features/compras/InventoryScreen.kt (solo añadir el acceso al diálogo)
- app/src/test/.../compras/IngredientUrlValidationTest.kt (nuevo)
- app/src/test/.../compras/UnitPriceCalculationTest.kt (nuevo)
- features/compras/ShoppingCalculations.kt (solo añadir la función de precio por unidad)

### 3.2 Prohibido
- ShoppingViewModel.kt, ShoppingListScreen.kt (aprobados en 0026)
- ShoppingItemEntity, StockItemEntity, Ingredient (aprobados)
- features/recetario/**, features/planificador/**, features/home/**
- Scraping o llamadas de red (va en C-GEM-0029, tras la investigación)
- review.md, agents/STATUS.md
- Nuevas dependencias. Mergear a main.

## 4. Implementación

### A. IngredientStoreUrlEntity
    id: Long (autoGenerate)
    ingredientId: Long (FK a Ingredient, ON DELETE CASCADE, indexada)
    storeId: String (FK a StoreEntity, indexada)
    url: String
    packageQuantity: Double
    packageUnit: String
    label: String = ""          // opcional, ej. "paquete 1 kg"
    lastPrice: Double? = null
    lastUnitPrice: Double? = null
    currency: String = "EUR"
    lastCheckedAt: Long? = null
    lastStatus: String = "PENDING"   // PENDING | OK | ERROR | NOT_FOUND
    lastError: String = ""
Índice único en (ingredientId, storeId, url) para evitar duplicados exactos,
permitiendo varios formatos de la misma tienda.

### B. Función pura de precio por unidad — OBLIGATORIA
En ShoppingCalculations.kt añadir:
internal fun computeUnitPrice(
price: Double,
packageQuantity: Double,
packageUnit: String,
canonicalUnit: String,
conversions: List<UnitConversionEntity>,
ingredientId: Long?
): Double?
Reglas:
- Convierte packageQuantity de packageUnit a canonicalUnit usando convertToCanonical.
- Si la conversión devuelve null, devuelve null (no se puede comparar).
- Si packageQuantity <= 0 o price < 0, devuelve null.
- Resultado = price / cantidadConvertida.
  Los tests DEBEN invocarla directamente.

### C. Validación de alta
En IngredientUrlsDialog, validar antes de guardar:
- URL con esquema http/https y host no vacío (reutilizar la validación existente)
- packageQuantity > 0
- packageUnit no vacía y perteneciente a COMMON_UNITS
- tienda seleccionada de la lista existente
  Si falta el tamaño de paquete: impedir guardar y explicar
  "Sin el tamaño del paquete no se puede comparar por unidad".

### D. IngredientUrlsDialog
- Se abre desde InventoryScreen para un ingrediente concreto.
- Lista las URLs ya registradas: tienda, tamaño, URL, último precio si existe.
- Permite añadir, editar y eliminar.
- Muestra el precio por unidad calculado cuando sea posible, o
  "No comparable: unidad sin conversión" cuando computeUnitPrice devuelva null.
- NO hace peticiones de red. Los precios se introducen a mano por ahora.

### E. Migración v6 → v7
- Crear la tabla nueva. No destructiva.
- Migrar las observaciones de precio existentes que tengan productUrl no vacía
  a IngredientStoreUrlEntity, emparejando ingrediente por nombre case-insensitive
  y tienda por nombre. packageQuantity queda en 0 y lastStatus en "PENDING"
  cuando no se pueda inferir.
- Registrar en el log cuántas observaciones no se pudieron migrar.
- PROHIBIDO inventar tamaños de paquete.

## 5. Criterios de aceptación (por CASO)
- [ ] AC-1: existe un test que verifica computeUnitPrice(2.00, 1.0, "kg", "g", ...) = 0.002
- [ ] AC-2: existe un test que verifica el caso 500 g a 1.20 → 0.0024 por gramo,
  y que es MAYOR que 1 kg a 2.00 → 0.002 (el paquete barato no es el barato)
- [ ] AC-3: existe un test que verifica que packageQuantity = 0 devuelve null
- [ ] AC-4: existe un test que verifica que una unidad sin conversión devuelve null
- [ ] AC-5: se pueden registrar varias URLs del mismo ingrediente en tiendas distintas
- [ ] AC-6: se pueden registrar dos formatos de la misma tienda sin colisión
- [ ] AC-7: guardar sin tamaño de paquete está impedido y muestra el motivo
- [ ] AC-8: eliminar una URL no borra el ingrediente ni la tienda
- [ ] AC-9: la migración v6→v7 conserva todas las filas existentes
- [ ] AC-10: assembleDebug compila
- [ ] AC-11: testDebugUnitTest pasa sin reducir el conteo previo (75)
- [ ] AC-12: changed-files.txt contiene SOLO archivos de 3.1

## 6. Verificación obligatoria
    git diff main...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase, salida literal COMPLETA:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 7. Entrega
En agents/gemini/executions/C-GEM-0027-urls-ingrediente/
- report.md con hashes FRESCOS de git log --oneline -5, lista de archivos, conteo completo
- changed-files.txt generado con Out-File -Encoding utf8 tras el último commit de código
- logs/ completos
  PROHIBIDO diff.patch. PROHIBIDO `>` de PowerShell.
  Push de la rama al terminar.

## 8. Reglas
1. No salir del alcance. Sin red en este contrato.
2. Bloqueo → report.md y DETENERSE. No afirmar resultados no ejecutados.
3. Commits en feat/spec-006-urls. NO tocar main.