# Preparación de ARPCShop 1.0

La candidata usa el identificador `com.arpc.shop`. Antes de firmar, comprobar en Play Console y en los dispositivos privados si existe una instalación distribuida. Conservar su certificado y escoger un código de versión superior al último publicado. El valor inicial 1 solo sirve para un primer lanzamiento.

## Compilación y pruebas

Desde la raíz, con JDK 17 o 21 y Android SDK 36 instalado, ejecutar en PowerShell

    .\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease :app:bundleRelease
    .\gradlew.bat :app:connectedDebugAndroidTest

Usar dispositivos de prueba aislados. Probar API 26 y una versión reciente, sin red, con tema claro y oscuro, TalkBack y escala de texto al 200 %. Importar un archivo local, editar, crear una plantilla de dos semanas, copiarla y confirmar una preparación. Reiniciar y comprobar los datos. Comparar tres arranques en frío con el mismo dispositivo y variante. Los tiempos de emulador debug no certifican rendimiento de producción.

## Firma y canales

1. Usar Generate Signed Bundle / APK de Android Studio con el almacén autorizado fuera del proyecto. Mantener las contraseñas en el gestor de secretos. No incluirlas en comandos ni informes.
2. Para distribución privada, firmar el APK con la clave de instalación. Para Play, firmar el AAB con la clave de subida. Si Play usa otra clave de instalación, verificar la compatibilidad antes de alternar canales.
3. En una terminal con las herramientas de Android y JDK disponibles, definir las variables de ruta y verificar los archivos firmados.

        apksigner verify --verbose --print-certs $apk
        jarsigner -verify -verbose -certs $aab
        java -jar $bundletool validate --bundle=$aab
        Get-FileHash -Algorithm SHA256 $apk,$aab

4. Comparar las huellas con el registro del canal. Verificar instalación limpia y actualización sobre una versión anterior con datos de prueba usando `adb install -r`. No desinstalar para resolver un conflicto de firma. La app excluye sus datos de las copias automáticas.
5. Revisar la ficha, privacidad, seguridad de datos y [requisitos de API de Play](https://support.google.com/googleplay/android-developer/answer/11926878?hl=es). Verificar compatibilidad de las bibliotecas nativas con páginas de 16 KB y consultar el informe previo al lanzamiento en el canal de prueba autorizado.
6. Archivar evidencias y solicitar aceptación humana. No distribuir artefactos sin firma. Ante fallos, detener el despliegue y preparar una corrección con código de versión superior que conserve la base de datos.
