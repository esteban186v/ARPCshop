# C-GEM-0019-regresion

SPEC-003 · T-006 · Codex en sustitución de Gemini · 2026-12-20

Se migró a compileSdk y targetSdk 36, AGP 8.13.0 y Espresso 3.7.0. OfflineTest importa un TXT, edita y asigna la receta, confirma la preparación, copia la plantilla y reabre Room. Se comprobó el manifiesto con modo avión en API 37.

## Verificación conjunta

Gradle completó 140 tareas, con 54 pruebas unitarias release sin fallos ni omisiones. Lint registró 0 errores y 15 avisos de versiones. El directorio alternativo app/build/spec003-verified evitó un bloqueo de la caché de lint en Windows. Se escapó la letra de unidad en local.properties, archivo local excluido de Git.

En el emulador temporal API 37 con modo avión activo se instalaron ambas APK de depuración y se ejecutaron por separado las clases MigrationTest (2), OfflineTest (1) y DraftTest (1). Pasaron las cuatro. La prueba de interfaz exigió actualizar Espresso 3.6.1 a 3.7.0. No se repitió la suite en un único proceso tras el cierre inicial.

Arranques en frío con am start -S -W en debug, en milisegundos, 11431, 10813 y 7138. Mediana 10813. Medir en dispositivo físico con la versión firmada antes de evaluar el rendimiento final.

Base de diff.patch en 06f6895. Los parches son complementarios. Ver logs y la verificación conjunta de C-GEM-0019-regresion.
