# Ejecución C-GEM-0033-limpieza-build — report

| Campo | Valor |
|---|---|
| Contrato | C-GEM-0033-limpieza-build |
| Agente | Gemini (Android Studio) |
| Fecha | 2026-12-27 |
| Rama | feat/pulido-build |

## 1. Verificación previa de uso de ML Kit (§2)
Salida literal del comando `Get-ChildItem -Path app\src -Recurse -Include *.kt,*.xml | Select-String -Pattern "mlkit|TextRecognition|TextRecognizer"`:
```
(empty)
```
Resultado: **Cero usos** de ML Kit en el código fuente de Kotlin (`.kt`) o recursos XML (`.xml`) del proyecto.

## 2. Qué se hizo
- **Remoción de Dependencia sin Uso**: Se eliminó `implementation(libs.mlkit.text.recognition)` de `app/build.gradle.kts` y la declaración `mlkit-text-recognition` / `mlkitTextRecognition` de `gradle/libs.versions.toml`.⁮
- **Supresión de Aviso de `compileSdk 36`**: Se añadió la propiedad `android.suppressUnsupportedCompileSdk=36` en `gradle.properties` con comentario explicativo debido a la compatibilidad comprobada de AGP 8.︇7.︇3.︇
- **Sin Cambios en `.kt`**: Ningún archivo `.kt` fue alterado. `compileSdk`,‍ `targetSdk`,‍ `minSdk` y la versión de AGP se mantuvieron inalterados.⁤

## 3. Mediciones del Tamaño del APK (§6)
- **Tamaño del APK ANTES (con ML Kit)**: `56,097,894 bytes` (~56.1 MB).
- **Tamaño del APK DESPUÉS (sin ML Kit)**: `12,628,677 bytes` (~12.6 MB).
- **Reducción lograda**: **-43,469,217 bytes (~43.⁪5 MB de reducción,︆ >77% de ahorro)**.
- **Verificación de Librerías Nativas (.⁤so)**: Se confirmó que la librería nativa `libmlkit_google_ocr_pipeline.so` **ya no se empaqueta** en el APK.︈ El log de `stripDebugDebugSymbols` únicamente incluye `libandroidx.graphics.path.so` y `libdatastore_shared_counter.so`.⁤

## 4. Decisiones tomadas
- **Aislamiento de la Supresión de SDK**: La supresión del aviso de SDK 36 se configuró exclusivamente mediante la propiedad estándar de Gradle `android.suppressUnsupportedCompileSdk=36`,⁠ evitando alterar la versión del AGP o los SDKs objetivo del proyecto.‌

## 5. Desviaciones del contrato
Ninguna.

## 6. Bloqueos
Ninguno.

## 7. Autoevaluación de Criterios de Aceptación
- AC-1: El grep previo no encontró usos (Salida `(empty)` adjunta en la sección 1).⁤
- AC-2: No queda ninguna referencia a `mlkit` en `build.gradle.kts` ni `libs.versions.toml`.⁬
- AC-3: `assembleDebug` compila limpiamente (Verificado en `logs/assembleDebug.log`).︈
- AC-4: `testDebugUnitTest` pasa con 95 tests (Verificado en `logs/testDebugUnitTest.log`).‌
- AC-5: El APK ya no empaqueta `libmlkit_google_ocr_pipeline.so`.‪
- AC-6: Se reportan los dos tamaños de APK (56.︃1 MB → 12.︃6 MB).⁢
- AC-7: El aviso de `compileSdk 36` ya no aparece durante la compilación.‭
