# Contrato C-GEM-0026 — Lista de compras con stock real y mínimo

| Campo | Valor |
|---|---|
| Spec | SPEC-006-compras-stock-precios |
| Requisitos | R-1, R-2, R-3, R-4 |
| Agente | Gemini |
| Rama | feat/spec-006-lista-stock |
| Estado | EMITIDO |
| Depende de | C-GEM-0025 + R1 (cimiento) |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el merge de feat/spec-006-cimiento. Si no: DETENERSE.
git checkout -b feat/spec-006-lista-stock
Pegar salida FRESCA de git log en report.md.

## 1. Objetivo
Que la lista de compras muestre, por ingrediente: necesidad del período, stock actual,
mínimo, y cantidad a comprar calculada. Que el mínimo sea editable y prellenable
desde la necesidad del mes.

## 2. Contexto obligatorio
- core/database/ShoppingItemEntity.kt (ya tiene quantityValue, stockAtGeneration,
  minAtGeneration, toBuyQuantity desde 0025)
- core/database/StockItemEntity.kt (ya tiene minThreshold)
- core/repository/ShoppingRepository.kt
- features/compras/ShoppingViewModel.kt
- features/compras/ShoppingListScreen.kt
- features/compras/InventoryScreen.kt
- features/compras/ShoppingIngredientAggregation.kt (isConflict)

## 3. Alcance
### 3.1 Permitido
- features/compras/ShoppingViewModel.kt
- features/compras/ShoppingListScreen.kt
- features/compras/InventoryScreen.kt
- features/compras/ShoppingCalculations.kt (nueva, función pura)
- core/repository/ShoppingRepository.kt
- core/database/ShoppingDao.kt
- app/src/test/.../compras/ShoppingCalculationsTest.kt (nuevo)
- app/src/test/.../compras/ShoppingViewModelStockTest.kt (nuevo)

### 3.2 Prohibido
- Entidades y AppDatabase (aprobadas en 0025)
- features/recetario/**, features/planificador/**, features/home/**
- StoreEntity, PriceObservationEntity (van en C-GEM-0027)
- review.md, agents/STATUS.md
- Nuevas dependencias. Mergear a main.

## 4. Implementación

### A. ShoppingCalculations.kt — función pura OBLIGATORIA
    internal fun computeToBuy(needed: Double, current: Double, min: Double): Double
Regla: max(0, max(needed, min) − current).
El mínimo actúa como piso: aunque needed sea 0, si current < min se compra hasta min.
Los tests DEBEN invocarla directamente. Prohibido reimplementar la fórmula en el test.

### B. ShoppingViewModel
- Cargar el stock por ingredientId desde el repositorio.
- Por cada ítem agregado con ingredientId:
    - current = stock del ingrediente (0.0 si no hay registro)
    - min = minThreshold del stock
    - needed = cantidad agregada del período
    - toBuyQuantity = computeToBuy(needed, current, min)
    - rellenar stockAtGeneration y minAtGeneration como snapshot
- Ítems sin ingredientId o con isConflict: mostrarlos aparte, sin calcular toBuy.
- No perder el estado isPurchased al regenerar.

### C. ShoppingListScreen
Por cada ítem mostrar en una fila o tarjeta:
- nombre del ingrediente
- "Necesario: X {unidad}"
- "En stock: Y {unidad}"
- "Mínimo: Z {unidad}"
- "Comprar: W {unidad}" destacado
- checkbox de comprado (ya existe, conservar)
  Sección separada "Revisar unidades" para los ítems en conflicto, con la cantidad
  original y su unidad, y texto explicativo de por qué no se pudo sumar.
  Si toBuy = 0: mostrar el ítem atenuado con "Suficiente en stock".

### D. InventoryScreen
- Hacer editable minThreshold por ingrediente (campo numérico + guardar).
- Botón "Usar necesidad del mes como mínimo" que:
    - calcula la necesidad del período para ese ingrediente
    - la propone en el campo, editable antes de confirmar
    - no guarda sin confirmación del usuario
- Registrar el cambio como ajuste con motivo AJUSTE (el historial ya existe).

### E. ShoppingRepository / ShoppingDao
Añadir solo las consultas necesarias para leer stock por ingredientId y actualizar
minThreshold. No modificar esquemas.

## 5. Criterios de aceptación (por CASO, no por conteo)
- [ ] AC-1: existe un test que verifica computeToBuy(1000, 200, 0) = 800
- [ ] AC-2: existe un test que verifica el piso: computeToBuy(0, 100, 500) = 400
- [ ] AC-3: existe un test que verifica que nunca da negativo: computeToBuy(100, 900, 0) = 0
- [ ] AC-4: existe un test de ViewModel que verifica que un ítem con stock 200 y
  necesidad 1000 expone toBuyQuantity = 800 y stockAtGeneration = 200
- [ ] AC-5: existe un test que verifica que un ítem en conflicto NO recibe toBuyQuantity
- [ ] AC-6: la lista muestra necesario, stock, mínimo y comprar por ingrediente
- [ ] AC-7: el mínimo es editable en InventoryScreen y persiste
- [ ] AC-8: el botón de prellenado propone la necesidad del mes sin guardar automáticamente
- [ ] AC-9: los ítems en conflicto aparecen en sección separada con su unidad original
- [ ] AC-10: isPurchased se conserva al regenerar la lista
- [ ] AC-11: assembleDebug compila
- [ ] AC-12: testDebugUnitTest pasa sin reducir el conteo previo (70)
- [ ] AC-13: changed-files.txt contiene SOLO archivos de 3.1

## 6. Verificación obligatoria
    git diff main...HEAD --name-only
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Conteo por clase, salida literal COMPLETA en report.md:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

## 7. Entrega
En agents/gemini/executions/C-GEM-0026-lista-stock-minimo/
- report.md con hashes FRESCOS, lista de archivos, conteo completo
- changed-files.txt regenerado con Out-File -Encoding utf8, salida COMPLETA
- logs/ completos
  PROHIBIDO diff.patch. PROHIBIDO `>` de PowerShell.
  Push de la rama al terminar.

## 8. Reglas
1. No salir del alcance.
2. Bloqueo → report.md y DETENERSE. No afirmar resultados no ejecutados.
3. Commits en feat/spec-006-lista-stock. NO tocar main.