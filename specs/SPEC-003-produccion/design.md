# SPEC-003 — ARPCShop 1.0 offline · Design

APROBADA · Gate 1 confirmado por el usuario el 20/12/2026. Ejecución con Codex como alternativa autorizada a Gemini.

## 1. Arquitectura
Mantener Compose Material 3, Koin y Room. Separar observación de preparaciones y renderizado. Sustituir runBlocking en MenuDetailViewModel por flujos de Room y medir el cambio con el mismo conjunto de datos.

## 2. Datos
Exportar esquemas y probar 1→2, 2→3, 3→4 y 2→4 con bases de prueba. Verificar las rutas completas hasta v4. No reconstruir datos históricos sin evidencia. Guardar la secuencia de días de cada plantilla y copiar en transacción. Si hace falta cambiar el esquema, documentar y probar la migración antes de usarla.

## 3. Contratos internos
Usar estado recuperable para el borrador y fechas locales de calendario. Modelar la plantilla por semana y día. Si el destino es más largo, repetir el ciclo completo. Las plantillas antiguas sin orden fiable requieren advertencia y revisión.

## 4. Decisiones de interfaz
Aplicar docs/PLANIFICADOR-UX.md. Unificar jerarquía, identidad del icono, acciones y estados vacíos. Ofrecer descripciones específicas al eliminar y confirmar antes de borrar. Revisar contraste en tema claro y oscuro.

## 5. Riesgos
Mantener com.arpc.shop. Revisar inclusión de datos personales en backups y registros. No cambiar la clave de actualización. Proveer credenciales fuera de Git únicamente al firmar. No publicar desde Gradle.

## 6. Pruebas y entrega
Ejecutar testReleaseUnitTest, lintRelease, assembleRelease y bundleRelease. Probar sin red en API 26 y una API reciente, rotación, fuente ampliada, TalkBack y reinicio. Registrar tres arranques en frío por configuración. Validar APK con apksigner y AAB con bundletool y jarsigner. Adjuntar report.md, diff.patch, logs y evidencia por contrato. Auditar en review.md antes de solicitar integración humana.
