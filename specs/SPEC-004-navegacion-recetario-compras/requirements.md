# SPEC-004 — Navegación, recetario y compras · Requirements

BORRADOR · Pendiente del Gate Humano 1 de specs/README.md.

## 1. Problema / objetivo
Completar la navegación principal y el flujo de recetas. Añadir listas de compra, stock, precios y gasto mensual a partir de datos trazables, ademas no se realiza scraping de precios.

## 2. Contexto
Android Compose, Material 3, Room, almacenamiento local y modo offline-first. La app almacena ingredientes, cantidades de receta y menús. Aún no tiene lista de compras, existencias ni precios por tienda, ni comparaci?n de precios entre tiendas configuradas por el usuario

## 3. Historias
- HU-1. Quiero abrir Inicio, Recetas, Planificador o Compras desde la barra inferior y volver a pantallas previas.
- HU-2. Quiero crear una receta o una variante existente y completar cantidades con unidades válidas.
- HU-3. Quiero saber cuándo se guardó, modificó o eliminó un elemento.
- HU-4. Quiero planificar compras, registrar existencias y precios y consultar consumo, gasto mensual y precios en las p?ginas web de los productos de la lista de compras.

## 4. Criterios de aceptación
- AC-1. La barra inferior mostrará cuatro destinos con iconos de casa, tenedor y cuchillo, calendario y carrito. Aparecerá en Inicio y Recetas y permitirá acceder a las secciones sin perder borradores abiertos. Atrás seguirá el historial.
- AC-2. Al crear receta se ofrecerá receta nueva o variante de una receta seleccionable. La variante guardará la relación con su receta original.
- AC-3. Cada ingrediente requerirá cantidad y unidad no vacía, elegida de un catálogo común. Se podrá escribir para filtrar el catálogo. Un valor fuera de él no se podrá guardar.
- AC-4. Tras guardar, modificar o eliminar recetas, aparecerá confirmación breve de resultado. Un fallo indicará que la operación no terminó.
- AC-5. Los campos de cantidad y unidad tendrán alineación, anchura y etiquetas consistentes. El botón Guardar seguirá accesible al editar pasos con el teclado abierto.
- AC-6. El detalle identificará la acción como “Crear variante”. “Semana siguiente” mantendrá alineación centrada.
- AC-7. La lista de compras mostrará ingredientes requeridos por los menús programados para el mes siguiente, cantidades agregadas y estado de compra.
- AC-8. La navegación ofrecerá acceso directo a Compras y a Inventario. Inicio mostrará el nivel de stock por debajo del umbral configurado y el estado de la confirmación de las comidas de hoy.
- AC-9. Al abrir la app durante el día, si hay preparaciones planificadas sin confirmar, el usuario podrá confirmar individualmente cuáles se prepararon. No confirmar una comida no descontará stock. La confirmación será idempotente.
- AC-10. Para cada comida preparada, el usuario podrá aceptar las cantidades previstas de sus recetas o ajustarlas antes del descuento. Se registrará un movimiento de inventario por ingrediente, unidad, cantidad, comida y fecha. Editar o revertir la confirmación actualizará esos movimientos una sola vez.
- AC-11. El usuario podrá registrar stock inicial, unidad y fecha y ver la cantidad restante del mes en curso. Cada ajuste tendrá origen y se podrá revertir.
- AC-12. El usuario podrá registrar manualmente precio, moneda, tienda y fecha. Los precios mostrarán tienda y antigüedad. Cuando el precio provenga de scraping, la fila incluirá una acción junto al precio que abra el enlace del producto en la tienda. El usuario podrá editar y guardar el precio observado, registrando la corrección como valor manual con su fecha.
- AC-13. El gasto mensual y los ingredientes de mayor consumo se calcularán solo desde movimientos y compras pagadas registradas. Mostrarán periodo y unidad. Compras planificadas no contarán como gasto.
- AC-14. El usuario configura regi?n y supermercados. Cuando haya una fuente compatible, la app podr? buscar precios en esas tiendas. Si no hay integraci?n, el usuario podr? a?adir una URL de producto o de una o varias tiendas. Cada resultado muestra precio, moneda, tienda, fecha y enlace de origen. Si el scraping no obtiene el precio, se podr? ingresar manualmente. El usuario puede abrir el enlace junto al precio, corregirlo y guardar un valor manual fechado. La correcci?n conserva el dato previo y no se sobrescribe sin acci?n del usuario.
- AC-15. Al filtrar el planificador por categoría, el usuario podrá seleccionar varias categorías y volver a incluir una receta compatible en varios días o comidas. La selección de un día no eliminará las asignaciones de los demás.
- AC-16. En el formulario de menú, “Semana siguiente” aparecerá centrado junto a la acción “Desde hoy”.

## 5. Fuera de alcance
Sincronización remota, pagos, pedidos, precios inventados o extracción de sitios hasta seleccionar y validar una fuente pública y compatible.

## 6. Supuestos y preguntas abiertas
- El primer release mantiene datos locales y captura manual.
- Definir moneda predeterminada y conversión entre unidades antes de sumar stock con unidades distintas.
- Para scraping se necesita acordar región, tiendas y fuentes permitidas. Hasta entonces se implementa registro manual.
- Los enlaces y tiendas iniciales dependen de la región y tiendas que se acuerden para el contrato de scraping. No se fabricarán enlaces de producto.
- El stock inicial requiere carga manual. El consumo solo se estima con movimientos o recetas efectivamente preparadas, no a partir del menú previsto.
- La confirmación diaria se solicita solo si existe al menos una preparación pendiente para la fecha local actual. Reabrir la app no vuelve a descontar una confirmación existente.
- El stock bajo se define con umbral configurable por ingrediente y unidad.
