# Contrato C-GEM-0032 — Verificar migraciones Room en dispositivo

| Campo | Valor |
|---|---|
| Agente | Gemini |
| Rama | feat/pulido-migraciones |
| Riesgo | ALTO. Las migraciones tocan datos reales del usuario. |
| Estado | EMITIDO — bloqueado hasta tener AVD estable o dispositivo real |

## 0. Precondición OBLIGATORIA
    adb devices
    adb shell getprop ro.build.version.sdk
Requisitos:
- Debe aparecer un dispositivo en estado "device".
- El nivel de API debe ser ESTABLE (34 o 35). Si devuelve 36+ o una imagen
  preview, DETENERSE y reportarlo: el instalador de paquetes falla en esas imágenes.
- Verificar instalación antes de nada:
  adb install -r -t app\build\outputs\apk\debug\app-debug.apk
  Si no dice "Success", DETENERSE. No tiene sentido ejecutar tests sin poder instalar.

  git checkout main
  git checkout -b feat/pulido-migraciones

## 1. Objetivo
Ejecutar de verdad las migraciones v5→v6 y v6→v7 con datos, y adjuntar la evidencia.
Hasta hoy NUNCA se han ejecutado en un dispositivo. Es el único riesgo abierto.

## 2. Contexto
- app/src/androidTest/java/com/arpc/shop/MigrationTest.kt
- app/src/androidTest/java/com/arpc/shop/RoomPersistenceTest.kt
- core/database/AppDatabase.kt (MIGRATION_5_6, MIGRATION_6_7)
- app/schemas/.../5.json, 6.json, 7.json

## 3. Alcance
### 3.1 Permitido
- app/src/androidTest/java/com/arpc/shop/MigrationTest.kt
- agents/gemini/executions/C-GEM-0032-migraciones-dispositivo/**

### 3.2 Prohibido
- Tocar código de producción. Este contrato VERIFICA, no cambia comportamiento.
- Modificar AppDatabase, entidades, DAOs o los esquemas JSON
- Si una migración tiene un bug: REPORTARLO y DETENERSE. No arreglarlo aquí.
- Mergear a main

## 4. Trabajo

### A. Inventario de cobertura
Listar qué migraciones cubre hoy MigrationTest.kt. Reportar explícitamente:
- ¿Existe test para v5→v6? ¿Para v6→v7?
- ¿Existe test para la cadena completa v5→v7?

### B. Añadir los casos que falten
Si falta alguno, añadirlo con MigrationTestHelper:
- Insertar datos reales en la versión origen (recetas, ingredientes, menús,
  stock con minThreshold, items de compra, tiendas, observaciones de precio)
- Ejecutar la migración
- Verificar que TODAS las filas sobreviven con sus valores
- Verificar que ingredientId se emparejó por nombre donde correspondía
- Verificar que las filas no emparejadas quedan con ingredientId NULL,
  nunca con un id inventado
- Verificar que quantityValue se parseó desde quantity:String
- Verificar que las conversiones universales quedaron sembradas
- v6→v7: verificar que las observaciones con productUrl se migraron a
  IngredientStoreUrlEntity y que packageQuantity queda 0 cuando no se pudo inferir

### C. Ejecución real
    gradlew :app:connectedDebugAndroidTest --console=plain
Adjuntar el log COMPLETO. Reportar el número REAL de tests ejecutados.
Si dice "Finished 0 tests", eso es un FALLO, no un éxito.

## 5. Criterios de aceptación
- [ ] AC-1: adb install devuelve Success (evidencia pegada)
- [ ] AC-2: connectedDebugAndroidTest ejecuta un número > 0 de tests
- [ ] AC-3: existe test ejecutado para v5→v6 con datos y verificación de filas
- [ ] AC-4: existe test ejecutado para v6→v7 con datos y verificación de filas
- [ ] AC-5: existe test ejecutado para la cadena v5→v7
- [ ] AC-6: se verifica que las filas no emparejadas quedan con ingredientId NULL
- [ ] AC-7: se reporta el conteo real de tests de instrumentación ejecutados
- [ ] AC-8: testDebugUnitTest sigue pasando con 101 tests (sin regresión)

## 6. Entrega
En agents/gemini/executions/C-GEM-0032-migraciones-dispositivo/
- report.md: inventario de cobertura, qué se añadió, resultado REAL de la ejecución,
  decisiones, bloqueos. SIN hashes, SIN lista de archivos, SIN diff.patch.
- logs/connectedDebugAndroidTest.log completo con Out-File -Encoding utf8
- logs/testDebugUnitTest.log
  PROHIBIDO `>` de PowerShell.

## 7. Regla de honestidad
Si el dispositivo no permite instalar, DECLARARLO y detenerse.
Un bloqueo declarado es un resultado válido. Afirmar migraciones verificadas
sin haberlas ejecutado no lo es.