# SPEC-003 — ARPCShop 1.0 offline · Requirements

APROBADA · Gate 1 confirmado por el usuario el 20/12/2026. Ejecución con Codex como alternativa autorizada a Gemini.

## 1. Objetivo
Preparar una candidata de lanzamiento verificable para distribución privada y Google Play.

## 2. Contexto
Android, un teléfono, datos locales, sin servicios de pago. La base incluye los cambios locales de SPEC-002 aún sin integrar.

## 3. Historias
- HU-1. Quiero actualizar sin perder mis recetas, menús ni preparaciones.
- HU-2. Quiero planificar varias semanas sin conexión y recuperar mis cambios al rotar el teléfono.
- HU-3. Como responsable de distribución quiero comprobar la versión y firma antes de instalar o publicar.

## 4. Criterios de aceptación
- AC-1. Al actualizar desde cada esquema soportado, la app conservará datos y relaciones. Una prueba por ruta validará Room y los registros de muestra.
- AC-2. Al copiar dos semanas con dos lunes diferentes, la app conservará ambos en orden. Si falta una receta, avisará y permitirá reemplazarla.
- AC-3. Al rotar el formulario se conservarán nombre, fechas y selección. Con texto al 200 % y TalkBack serán accesibles las acciones principales de Inicio, Recetario y Planificador.
- AC-4. Sin red, el usuario podrá importar un documento local, editar una receta, crear un menú y confirmar una preparación. Los datos persistirán al reiniciar.
- AC-5. Antes de distribuir se verificarán manifiesto final, copias de seguridad, permisos, ausencia de secretos y ausencia de consultas bloqueantes en el hilo principal del planificador.
- AC-6. Cada candidata deberá superar pruebas release, lint sin errores, instalación limpia y actualización. Se registrarán versión, SDK, hashes, tiempos de arranque y resultados.
- AC-7. Antes de entregar se comprobarán identidad de firma, instalación del APK, validación del AAB y requisitos vigentes del canal. Sin firma autorizada se marcarán los binarios como internos sin distribuir.

## 5. Fuera de alcance
Sincronización, cuentas, publicación automática, alta de claves y cambios de identificador.

## 6. Preguntas abiertas
Confirmar si existe una versión distribuida, su código de versión y la clave autorizada. No registrar contraseñas en el repositorio.
