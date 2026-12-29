# SPEC-002 — Planificador de Menús · Design

## 1. Enfoque (capas que se tocan)
- **UI**: Pantallas Compose (lista de menús,︃ formulario crear menú,⁡ vista de menú,︂
  HomeScreen mejorada, lista de plantillas).⁬
- **ViewModel**: MenuListViewModel, MenuFormViewModel, MenuDetailViewModel,
  HomeViewModel (actualizado), TemplateListViewModel.
- **Repository**: MenuRepository, MenuTemplateRepository.
- **DAO**: MenuDao, MenuDayDao, MenuMealDao, PreparationDao.
- **Modelo**: Entidades Room (Menu, MenuDay, MenuMeal, Preparation) + enums.
- **Navegación**: Compose Navigation (integración con NavGraph existente).︎

## 2. Modelo de datos (Room)

### Entidades

**Menu (menú)**
| Campo | Tipo | Notas |
|---|---|---|
| id | Long (PK) | Auto-generado |
| name | String | Nombre descriptivo (ej: "Menú semanal Diciembre") |
| startDate | Long | Timestamp fecha inicio |
| endDate | Long | Timestamp fecha fin |
| isTemplate | Boolean | True si es plantilla (sin fechas fijas) |
| createdAt | Long | Timestamp de creación |
| updatedAt | Long | Timestamp de última edición |

**MenuDay (día de menú)**
| Campo | Tipo | Notas |
|---|---|---|
| id | Long (PK) | Auto-generado |
| menuId | Long (FK) | CASCADE delete |
| date | Long | Timestamp del día específico |
| dayOfWeek | Int | 1=Lunes, 2=Martes, ..., 7=Domingo |

**MenuMeal (comida de menú)**
| Campo | Tipo | Notas |
|---|---|---|
| recipeId | Long? (FK) | Nullable. Null = slot sin receta asignada |
| menuDayId | Long (FK) | CASCADE delete |
| mealType | String | Enum: desayuno, merienda, postre, bebida, almuerzo, cena |
| recipeId | Long (FK) | Referencia a Recipe |

**Preparation (confirmación de preparación)**
| Campo | Tipo | Notas |
|---|---|---|
| id | Long (PK) | Auto-generado |
| menuMealId | Long (FK) | CASCADE delete |
| preparedAt | Long | Timestamp de confirmación |
| confirmed | Boolean | True si se preparó, False si se marcó como no preparada |

### Rеlасіоnеѕ y cоnѕultаѕ сlave

**Меnú соn días y cоmіdas:**
```kotlin
data class MenuWithDays(
    @Embedded val menu: Menu,
    @Relation(
        parentColumn = "id",
        entityColumn = "menuId"
    )
    val days: List<MenuDayWithMeals>
)

data class MenuDayWithMeals(
    @Embedded val day: MenuDay,
    @Relation(
        parentColumn = "id",
        entityColumn = "menuDayId"
    )
    val meals: List<MenuMealWithRecipe>
)# Contrato C-GEM-0009 — Modelo de datos y Repository (Planificador de Menús)

| Campo | Valor |
|---|---|
| Spec | SPEC-002-planificador |
| Tareas | T-001, T-002 |
| Agente | Gemini (Android Studio) |
| Estado | EMITIDO |
| Emitido | 2026-12-19 |
| Rama de trabajo | feat/spec-002-datos |

## 1. Objetivo
Implementar el modelo de datos completo del Planificador de Menús con Room (4 entidades,
relaciones, DAOs, migración v3→v4) y los repositorios correspondientes inyectados con Koin.

## 2. Contexto mínimo obligatorio
- `specs/SPEC-002-planificador/design.md` (sección 2: Modelo de datos)
- `specs/SPEC-002-planificador/requirements.md` (AC-1 a AC-15)
- Stack: Room 2.6.1, Koin 4.0.0 (versiones en `libs.versions.toml`)
- Estructura de paquetes: `com.arpc.shop.core.database/` y `com.arpc.shop.core.di/`
- El proyecto ya tiene entidades de SPEC-001 (Recipe, Ingredient, etc.) en AppDatabase versión 3.

## 3. Alcance
### 3.1 Permitido
- `app/src/main/java/com/arpc/shop/core/database/` (TODOS los archivos de entidades,
  relaciones, DAOs de planificador)
- `app/src/main/java/com/arpc/shop/core/database/AppDatabase.kt` (actualizar a versión 4)
- `app/src/main/java/com/arpc/shop/core/di/DatabaseModule.kt` (actualizar módulo Koin)
- `app/src/main/java/com/arpc/shop/core/di/PlanificadorModule.kt` (nuevo módulo Koin)
- `app/src/main/java/com/arpc/shop/core/repository/MenuRepository.kt` (nuevo)
- `app/src/main/java/com/arpc/shop/core/repository/MenuTemplateRepository.kt` (nuevo)
- `app/src/test/java/com/arpc/shop/core/repository/` (tests unitarios de repositorios)

### 3.2 Prohibido
- Implementar UI (Compose) todavía.
- Implementar lógica de negocio de features.
- Modificar entidades existentes de SPEC-001.
- Cambiar versiones de librerías.
- Eliminar tablas existentes.

## 4. Detalles de Implementación

### A. Entidades Room (según design.md sección 2)
1. `Menu`: id, name, startDate, endDate, isTemplate, createdAt, updatedAt.
2. `MenuDay`: id, menuId (FK CASCADE), date, dayOfWeek (1=Lunes...7=Domingo).
3. `MenuMeal`: id, menuDayId (FK CASCADE), mealType (String: desayuno/merienda/postre/bebida/almuerzo/cena), recipeId (FK).
4. `Preparation`: id, menuMealId (FK CASCADE), preparedAt, confirmed (Boolean).

### B. Relaciones Room
1. `MenuWithDays`: @Embedded Menu + @Relation days (List<MenuDayWithMeals>).
2. `MenuDayWithMeals`: @Embedded MenuDay + @Relation meals (List<MenuMealWithRecipe>).
3. `MenuMealWithRecipe`: @Embedded MenuMeal + @Relation recipe (Recipe).
4. `MenuMealWithPreparation`: @Embedded MenuMeal + @Relation preparation (Preparation?).

### C. DAOs
1. `MenuDao`: insert, update, delete, getById, getAll (Flow<List<Menu>>),
   getAllTemplates (Flow<List<Menu>> where isTemplate=true),
   getActiveMenusForDate(date), getMenuWithDays(menuId).
2. `MenuDayDao`: insert, insertAll (list), getByMenuId, deleteByMenuId.
3. `MenuMealDao`: insert, insertAll (list), getByMenuDayId, updateRecipe,
   deleteByMenuDayId, getPreparationsForDay(today).
4. `PreparationDao`: insert, update, getByMenuMealId, deleteByMenuMealId.

### D. Database
- Actualizar `AppDatabase` a versión 4 con las nuevas tablas.
- Implementar migración v3→v4 (crear las nuevas tablas).
- Mantener todas las tablas existentes de SPEC-001.

### E. Repositorios
1. `MenuRepository`: 
   - crearMenu(name, startDate, endDate, selectedDaysOfWeek): genera MenuDays para las fechas y días seleccionados.
   - obtenerMenuConDias(menuId): Flow<MenuWithDays>.
   - asignarRecetaACcomida(menuMealId, recipeId).
   - confirmarPreparacion(menuMealId, confirmed).
   - obtenerPreparacionesDelDia(today): Flow<List<MenuMealWithPreparation>>.
   - eliminarMenu(menuId).
2. `MenuTemplateRepository`:
   - guardarComoPlantilla(menuId, templateName): copia el menú con isTemplate=true y sin fechas.
   - listarPlantillas(): Flow<List<Menu>>.
   - crearMenuDesdePlantilla(templateId, newStartDate, newEndDate, selectedDaysOfWeek):
     copia la estructura de comidas ajustando las fechas al nuevo rango.
3. Los repositorios deben exponer Flows donde corresponda.

### F. Módulos Koin
- Actualizar `DatabaseModule` para proveer los nuevos DAOs.
- Crear `PlanificadorModule` para proveer MenuRepository y MenuTemplateRepository.
- Incluir PlanificadorModule en CoreModule.

## 5. Entregables
- [ ] Código fuente en `core/database/` (4 entidades + relaciones + 4 DAOs).
- [ ] Código fuente en `core/repository/` (2 repositorios).
- [ ] AppDatabase actualizado con migración v3→v4.
- [ ] PlanificadorModule registrado en Koin.
- [ ] Tests unitarios de MenuRepository (crear menú con días, asignar receta, confirmar preparación).
- [ ] Tests unitarios de MenuTemplateRepository (guardar como plantilla, crear desde plantilla).
- [ ] `report.md` + `diff.patch` + `logs/` en `agents/gemini/executions/C-GEM-0009-modelo-planificador/`.

## 6. Criterios de aceptación
- [ ] AC-Model: `gradlew :app:assembleDebug` compila sin errores.
- [ ] AC-Test: `gradlew :app:testDebugUnitTest` pasa con tests de repositorios.
- [ ] AC-DB: La migración v3→v4 se ejecuta sin errores al lanzar la app.
- [ ] AC-Dias: crearMenu genera correctamente los MenuDays para las fechas y días seleccionados.
- [ ] AC-Rel: MenuWithDays, MenuDayWithMeals, MenuMealWithRecipe devuelven datos correctamente en tests.
- [ ] AC-Plantilla: guardarComoPlantilla y crearMenuDesdePlantilla funcionan correctamente.
- [ ] AC-Koin: Todos los DAOs y repositorios son inyectables vía Koin.

## 7. Verificación obligatoria
    gradlew :app:testDebugUnitTest
    gradlew :app:assembleDebug

## 8. Entrega
Depositar TODO en: `agents/gemini/executions/C-GEM-0009-modelo-planificador/`

## 9. Reglas de ejecución
1. No salir del alcance. Si algo bloquea: documentarlo en report.md (Bloqueos) y DETENERSE.
2. Ambigüedad -> pregunta en report.md; prohibido inventar requisitos en silencio.
3. Commits pequeños en la rama `feat/spec-002-datos`; no tocar main.
4. No agregar dependencias ni cambiar versiones sin aprobación.

data class MenuMealWithRecipe(
    @Embedded val meal: MenuMeal,
    @Relation(
        parentColumn = "recipeId",
        entityColumn = "id"
    )
    val recipe: Recipe
)