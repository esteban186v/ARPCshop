# Contrato C-GEM-0030 — Eliminar deprecaciones y tests duplicados

| Campo | Valor |
|---|---|
| Spec | Pulido |
| Agente | Gemini |
| Rama | feat/pulido-deprecaciones |
| Riesgo | Bajo. Sin cambio de comportamiento. |

## 0. Precondición
    git checkout main
    git log --oneline -3
Debe aparecer el merge de feat/spec-002-calendario. Si no: DETENERSE.
git checkout -b feat/pulido-deprecaciones

## 1. Objetivo
Cero warnings de deprecación propios y sin tests redundantes.
PROHIBIDO cambiar comportamiento.

## 2. Alcance — ubicaciones EXACTAS del último build

### 2.1 Locale(String, String) → Locale.forLanguageTag
- features/planificador/MenuFormScreen.kt:87
- features/planificador/MenuFormViewModel.kt:128
- features/planificador/MenuListScreen.kt:56
- features/planificador/detail/MenuDetailScreen.kt:64
- features/planificador/template/CalendarDayPicker.kt:67

Reemplazo: Locale("es","ES") → Locale.forLanguageTag("es-ES")

### 2.2 Modifier.menuAnchor() → overload con MenuAnchorType
- features/compras/IngredientUrlsDialog.kt:276
- features/compras/IngredientUrlsDialog.kt:319
- features/recetario/form/IngredientSelector.kt:237
- features/recetario/form/NewIngredientDialog.kt:71

Reemplazo: Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
Import: androidx.compose.material3.MenuAnchorType
Si el campo es editable por el usuario, usar PrimaryEditable en ese caso concreto
y justificarlo en el reporte.

### 2.3 Icons.Filled.List → AutoMirrored
- navigation/NavGraph.kt:43
  Reemplazo: Icons.AutoMirrored.Filled.List

### 2.4 Tests duplicados a ELIMINAR
En app/src/test/.../compras/ShoppingIngredientAggregationTest.kt borrar SOLO estos tres,
que duplican cobertura ya existente con otros nombres:
- sameIngredientId_differentNames_groupAsOne
- missingCanonicalUnit_producesConflict
- nonConvertibleUnit_isNotSummedIntoGroup

Conservar los equivalentes del agente:
- sameIngredientIdWithDifferentNamesAggregatesIntoSingleGroup
- absentCanonicalUnitProducesConflict
- nonConvertibleUnitProducesConflictAndIsNotSummed

## 3. Prohibido
- Cambiar lógica, validaciones, cálculos o textos de UI
- Tocar entidades, DAOs, repositorios, AppDatabase
- Añadir o quitar dependencias
- Borrar cualquier otro test
- agents/STATUS.md, review.md
- Mergear a main

## 4. Criterios de aceptación
- [ ] AC-1: el build no emite ningún warning de deprecación en archivos del proyecto
- [ ] AC-2: los 5 Locale usan forLanguageTag y el formato de fecha visible no cambia
- [ ] AC-3: los 4 menuAnchor usan el overload con MenuAnchorType y los dropdowns siguen abriendo
- [ ] AC-4: NavGraph usa Icons.AutoMirrored.Filled.List
- [ ] AC-5: los 3 tests duplicados ya no existen y sus equivalentes siguen pasando
- [ ] AC-6: el conteo total BAJA de 98 a 95 de forma intencionada.
  Esto NO es una regresión: es la eliminación de redundancia.
- [ ] AC-7: assembleDebug compila
- [ ] AC-8: testDebugUnitTest pasa con 95 tests

## 5. Verificación obligatoria
    gradlew :app:assembleDebug --console=plain
    gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

Pegar en el chat la salida COMPLETA del conteo por clase:
Get-ChildItem app\build\test-results\testDebugUnitTest\*.xml | ForEach-Object { [xml]$x = Get-Content $_; "$($x.testsuite.tests) tests - $($x.testsuite.name)" }

Y confirmar que no quedan warnings propios:
Select-String -Path agents\gemini\executions\C-GEM-0030-deprecaciones\logs\assembleDebug.log -Pattern "^w:"

## 6. Entrega
En agents/gemini/executions/C-GEM-0030-deprecaciones/
- report.md: qué se cambió, decisiones (PrimaryEditable vs NotEditable), desviaciones, bloqueos.
  SIN hashes, SIN lista de archivos, SIN diff.patch.
- logs/assembleDebug.log y logs/testDebugUnitTest.log con Out-File -Encoding utf8
  PROHIBIDO `>` de PowerShell.
  Push de la rama al terminar.