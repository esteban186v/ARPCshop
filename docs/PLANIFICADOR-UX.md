# Planificador de menús

## Navegación

La barra inferior permite ir a **Inicio**, **Recetas**, **Menús** y **Plantillas**. La flecha **Volver** y el botón o gesto Atrás de Android recorren el mismo historial. Por ejemplo, si abres una receta desde el detalle de un menú, al volver se muestra ese menú.

Al cambiar de sección puedes usar Atrás para recuperar el borrador anterior. Pulsar Inicio vuelve a la raíz y cierra las pantallas intermedias. Guarda los cambios antes de volver a Inicio.

## Flujo implementado

1. En **Menús**, abre un menú y elige **Opciones de plantillas → Guardar como plantilla**. Revisa el nombre y confirma.
2. En **Plantillas**, elige una tarjeta. El contador indica cuántas comidas conservan una receta.
3. Escribe el nombre del nuevo menú, ajusta las fechas y revisa los días seleccionados. Las comidas vacías se pueden completar después de guardar.
4. Para quitar una plantilla, pulsa el icono de eliminar y confirma. Los menús generados se conservan.

## Decisiones de implementación

La entrada está en la barra inferior de la aplicación. La copia acepta un nombre nuevo en el repositorio para guardar el texto del formulario en la misma inserción. Ambas modificaciones amplían el alcance original de C-GEM-0013.

Room establece la referencia a la receta en nulo al eliminarla. El repositorio copia esa referencia sin verificarla de nuevo. La interfaz avisa sobre comidas sin receta porque los datos no distinguen una eliminación de una comida que siempre estuvo vacía.

## Siguientes mejoras y criterios de aceptación

1. **Menús de varias semanas.** Se conserva el orden de cada día semanal y se repite al ampliar el rango. Queda mostrar una vista previa antes de confirmar la copia.
2. **Recuperación del formulario.** La recreación de la actividad conserva nombre, fechas y días. Queda evaluar la recuperación tras el cierre del proceso.
3. **Accesibilidad.** Probar con TalkBack y texto al 200 %. Cada acción de eliminación debe identificar la plantilla y las acciones de la barra deben seguir accesibles en pantallas estrechas.
