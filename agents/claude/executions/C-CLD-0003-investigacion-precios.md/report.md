Voy a intentar descargar las tres páginas y sus robots.txt, y anotaré exactamente qué se puede verificar desde aquí.

He dejado el informe en INVESTIGACION-PRECIOS.md. Es parcial: no pude descargar el HTML crudo ni leer ningún robots.txt.

Tienda	¿Precio sin JavaScript?	Veredicto provisional
HiperDino	Sí, 1,49 € en un meta tag y en el texto	VIABLE
Mercadona	No aparece; la página exige JavaScript	SOLO_JS
Aldi	No verificado; mi lector rechazó el acceso por robots	BLOQUEADO

Para tu diseño, no basta con un extractor genérico de HTML. Necesitarás una estrategia por tienda, la región como dato de cada precio y la entrada manual como respaldo. Para empezar, pediría siempre la URL de un producto, porque la portada de una tienda no identifica qué precio extraer.

Para cerrar el contrato, abre en tu navegador estas tres direcciones y pégame su contenido:

https://tienda.mercadona.es/robots.txt
https://www.hiperdino.es/robots.txt
https://www.aldi.es/robots.txt

Si lo permiten, ejecuta después el script solo con las URLs autorizadas y sube la carpeta captura. No lo ejecutes con la de Aldi hasta revisar su robots.txt. Comprueba también qué precio muestra HiperDino con el código postal 38250.
Puedes capturar el HTML crudo en tu equipo con este script (capturar.sh, con bash o Git Bash). No es el fetcher, solo recoge evidencia:

bash
#!/usr/bin/env bash
UA="InvestigacionPrecios/0.1"
mkdir -p captura && cd captura || exit 1
i=1
for url in "$@"; do
origen=$(echo "$url" | grep -oE '^https?://[^/]+')
echo "$url $(date +%F)" > "log_$i.txt"
curl -sS -L --max-time 30 -A "$UA" -o "robots_$i.txt" \
-w "robots %{http_code} %{url_effective}\n" "$origen/robots.txt" >> "log_$i.txt" 2>&1
curl -sS -L --compressed --max-time 30 -A "$UA" -D "headers_$i.txt" -o "pagina_$i.html" \
-w "pagina %{http_code} %{url_effective}\n" "$url" >> "log_$i.txt" 2>&1
i=$((i+1))
done

Ejecútalo con bash capturar.sh "URL1" "URL2" "URL3", comprime la carpeta captura y súbela aquí. Indícame también el precio que ves en el navegador para cada producto, y si la tienda te pidió código postal o iniciar sesión, porque el precio puede depender de ello.

Con esos archivos puedo buscar el precio, citar el fragmento literal, revisar robots.txt y las señales anti-bot, y redactar docs/INVESTIGACION-PRECIOS.md. Si prefieres no usar el script, permite los dominios de las tiendas en la configuración de red y pásame las URLs.
