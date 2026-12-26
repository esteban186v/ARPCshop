# Contrato C-CLD-0003 — Investigación de obtención de precios por URL

| Campo | Valor |
|---|---|
| Spec | SPEC-006-compras-stock-precios |
| Agente | Claude (fuera del IDE) |
| Rama | feat/spec-006-urls (misma que 0027, solo docs) |
| Bloquea a | C-GEM-0028 (fetcher de precios) |

## 1. Objetivo
Determinar, para tiendas reales, si el precio de un producto se puede extraer
del HTML servido sin ejecutar JavaScript. Sin esta respuesta no se escribe el fetcher.

## 2. Insumo del usuario (obligatorio)
2 o 3 URLs exactas de producto, de tiendas distintas donde el usuario compre.
Sin URLs reales: DETENERSE y pedirlas.

## 3. Método
Para cada URL:
1. Descargar el HTML crudo (sin navegador, sin JS).
2. Buscar el precio en: JSON-LD (schema.org/Product), meta tags OpenGraph,
   JSON embebido en el HTML, y texto visible.
3. Registrar el fragmento literal donde aparece el precio, o constatar su ausencia.
4. Comprobar robots.txt del dominio y si permite el acceso a esa ruta.
5. Anotar si hay señales de anti-bot (Cloudflare, captcha, 403).

## 4. Entregable
`docs/INVESTIGACION-PRECIOS.md` con, por tienda:
- URL probada y fecha
- ¿Precio en HTML? Sí / No
- Ubicación exacta y fragmento literal
- Selector o ruta de extracción propuesta
- robots.txt: permitido / prohibido
- Anti-bot: sí / no
- Veredicto: VIABLE / SOLO_JS / BLOQUEADO

Y una recomendación final:
- Qué tiendas son automatizables y con qué estrategia
- Cuáles requieren precio manual como fallback
- Riesgos y frecuencia de refresco recomendada

## 5. Prohibido
- Tocar código Android
- Implementar el fetcher
- Inventar selectores no verificados en el HTML real
- Afirmar viabilidad sin haber descargado la página

## 6. Regla de honestidad
Si una URL no se pudo descargar, declararlo. Un "no verificado" es un resultado
válido; una afirmación sin evidencia no lo es.