# Contrato C-GEM-0033 — Quitar dependencia sin uso y silenciar aviso de SDK

| Campo | Valor |
|---|---|
| Agente | Gemini |
| Rama | feat/pulido-build |
| Evidencia previa | grep en app/src/**/*.kt: cero usos de mlkit/TextRecognition |

## 0. Precondición
    git checkout main
    git checkout -b feat/pulido-build

## 1. Objetivo
Reducir el APK eliminando ML Kit, que está declarado pero no se usa en ningún
archivo Kotlin del proyecto. Y dejar el build sin el aviso de compileSdk.

## 2. Verificación previa OBLIGATORIA
Antes de quitar nada, confirmar que no hay uso:
Get-ChildItem -Path app\src -Recurse -Include *.kt,*.xml | Select-String -Pattern "mlkit|TextRecognition|TextRecognizer"
Si aparece CUALQUIER uso: DETENERSE y reportarlo. No quitar la dependencia.

## 3. Alcance
### 3.1 Permitido
- app/build.gradle.kt → quitar implementation(libs.mlkit.text.recognition)
- gradle/libs.versions.toml → quitar la entrada mlkitTextRecognition y la librería
- gradle.properties → añadir android.suppressUnsupportedCompileSdk=36

### 3.2 Prohibido
- Tocar cualquier archivo .kt
- Cambiar compileSdk, targetSdk, minSdk o la versión de AGP
- Quitar cualquier otra dependencia
- Mergear a main

## 4. Nota sobre compileSdk
AGP 8.7.3 está probado hasta compileSdk 35; el proyecto usa 36.
Se suprime el aviso de forma explícita y documentada. Subir AGP es una decisión
aparte que no se toma en este contrato. Añadir un comentario en gradle.properties
explicando el motivo.

## 5. Criterios de aceptación
- [ ] AC-1: el grep previo no encontró usos, y se adjunta su salida (vacía)
- [ ] AC-2: no queda ninguna referencia a mlkit en build.gradle.kts ni libs.versions.toml
- [ ] AC-3: assembleDebug compila
- [ ] AC-4: testDebugUnitTest pasa con 95 tests (sin cambio)
- [ ] AC-5: el APK ya no empaqueta libmlkit_google_ocr_pipeline.so
- [ ] AC-6: se reporta el tamaño del APK antes y después
- [ ] AC-7: el aviso de compileSdk ya no aparece

## 6. Verificación
Medir antes de cambiar:
Get-ChildItem app\build\outputs\apk\debug\*.apk | Select-Object Name,Length
Cambiar, recompilar, y volver a medir:
gradlew :app:assembleDebug --console=plain
Get-ChildItem app\build\outputs\apk\debug\*.apk | Select-Object Name,Length
gradlew :app:testDebugUnitTest --rerun-tasks --console=plain

## 7. Entrega
En agents/gemini/executions/C-GEM-0033-limpieza-build/
- report.md con los dos tamaños de APK y la salida del grep previo.
  SIN hashes, SIN lista de archivos, SIN diff.patch.
- logs/ completos con Out-File -Encoding utf8. PROHIBIDO `>`.
  Push de la rama al terminar.
- 