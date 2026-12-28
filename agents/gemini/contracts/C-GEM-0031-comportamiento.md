# Contrato C-GEM-0031 — Correcciones de comportamiento confirmadas

| Campo | Valor |
|---|---|
| Agente | Gemini |
| Rama | feat/pulido-comportamiento |
| Depende de | C-GEM-0030 mergeado |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el merge de feat/pulido-deprecaciones. Si no: DETENERSE.
git checkout -b feat/pulido-comportamiento

## 1. Objetivo
Tres defectos confirmados por grep, no supuestos.

## 2. Alcance
### 2.1 Permitido
- features/home/HomeViewModel.kt
- features/home/HomeScreen.kt (solo el gancho de refresco al volver a primer plano)
- core/price/StoreAutomationPolicy.kt
- core/price/PriceFetcher.kt
- core/price/FetchOutcome.kt (nuevo)
- app/src/test/.../home/HomeViewModelTodayTest.kt (nuevo)
- app/src/test/.../price/StoreAutomationPolicyTest.kt (solo añadir casos)
- app/src/test/.../price/PriceFetchResultTest.kt (nuevo)

### 2.2 Prohibido
- features/compras/**, features/recetario/**, features/planificador/**
- Entidades, DAOs, repositorios, AppDatabase
- PriceExtractor.kt, ShoppingCalculations.kt
- Gradle, dependencias
- agents/STATUS.md, review.md. Mergear a main.

## 3. Implementación

### A. HomeViewModel — "hoy" debe poder cambiar de día
Defecto confirmado: todayPreparations es un val inicializado con
getTodayStartOfDayTimestamp() en la construcción. Si la app sigue abierta
pasada medianoche, muestra las preparaciones de ayer.

Solución:
- Inyectar un reloj: private val now: () -> Long = { System.currentTimeMillis() }
  como parámetro de constructor con default, para poder testearlo.
- private val todayTimestamp = MutableStateFlow(dayStart(now()))
- todayPreparations = todayTimestamp.flatMapLatest {
  menuRepository.obtenerPreparacionesDelDia(it)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
- fun refreshToday() { todayTimestamp.value = dayStart(now()) }
- Conservar la normalización a medianoche local existente.

En HomeScreen, llamar refreshToday() al volver a primer plano
(DisposableEffect con Lifecycle.Event.ON_RESUME). Nada más en la pantalla.

### B. isAutomatable — rechazar parámetros
Defecto confirmado: no comprueba la query. Añadir:
- Si uri.query no es null ni vacía → false.
  Mantener el resto de la lógica igual.

### C. PriceFetcher — separar la lógica de estado de la red
Crear FetchOutcome como sealed:
Success(price: Double, currency: String, unitPrice: Double?, packageHint: String?)
NotFound
Failure(message: String)

Extraer función PURA en PriceFetcher.kt:
internal fun applyFetchResult(
existing: IngredientStoreUrlEntity,
outcome: FetchOutcome,
now: Long
): IngredientStoreUrlEntity
Reglas:
- Success: actualiza lastPrice, currency, lastUnitPrice, lastCheckedAt = now,
  lastStatus = "OK", lastError = "".
- NotFound: lastStatus = "NOT_FOUND", lastError explicativo, lastCheckedAt = now.
  **Conserva lastPrice y lastUnitPrice anteriores.**
- Failure: lastStatus = "ERROR", lastError = message, lastCheckedAt = now.
  **Conserva lastPrice y lastUnitPrice anteriores.**
- PROHIBIDO borrar un precio conocido ante un fallo.
  PriceFetcher debe usar esta función en lugar de mutar el estado inline.

## 4. Criterios de aceptación (por CASO)
- [ ] AC-1: existe un test que, con reloj falso en día 1 y luego día 2,
  verifica que refreshToday() provoca una consulta con el timestamp del día 2
- [ ] AC-2: existe un test que verifica que sin refreshToday() el flujo sigue en día 1
- [ ] AC-3: existe un test que verifica isAutomatable false para una URL de
  hiperdino.es CON parámetros, y true para la misma sin parámetros
- [ ] AC-4: existe un test que verifica que applyFetchResult con Success actualiza
  precio, moneda, unidad y lastStatus OK
- [ ] AC-5: existe un test que verifica que applyFetchResult con Failure CONSERVA
  el precio anterior y marca ERROR con el mensaje
- [ ] AC-6: existe un test que verifica que applyFetchResult con NotFound CONSERVA
  el precio anterior y marca NOT_FOUND
- [ ] AC-7: los tests invocan las funciones de producción directamente
- [ ] AC-8: assembleDebug compila sin warnings propios
- [ ] AC-9: testDebugUnitTest pasa con ≥101 tests (95 + ≥6 nuevos)

## 5. Verificación
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain
Conteo por clase, salida literal COMPLETA pegada en el chat.

## 6. Entrega
En agents/gemini/executions/C-GEM-0031-comportamiento/
- report.md: qué se hizo, decisiones, desviaciones, bloqueos.
  SIN hashes, SIN lista de archivos, SIN diff.patch.
- logs/ completos con Out-File -Encoding utf8. PROHIBIDO `>`.
  Push de la rama al terminar.