# Planificador de menús

## Flujo implementado

1. En **Menús**, abre un menú y pulsa **Guardar como plantilla**. Revisa el nombre y confirma.
2. En **Menús → Plantillas**, elige una tarjeta. El contador indica cuántas comidas conservan una receta.
3. Escribe el nombre del nuevo menú, ajusta las fechas y revisa los días seleccionados. Las comidas vacías se pueden completar después de guardar.
4. Para quitar una plantilla, pulsa el icono de eliminar y confirma. Los menús generados se conservan.

## Decisiones de implementación

La entrada está en la barra superior de Menús. La copia acepta un nombre nuevo en el repositorio para guardar el texto del formulario en la misma inserción. Ambas modificaciones amplían el alcance original de C-GEM-0013.

Room establece la referencia a la receta en nulo al eliminarla. El repositorio copia esa referencia sin verificarla de nuevo. La interfaz avisa sobre comidas sin receta porque los datos no distinguen una eliminación de una comida que siempre estuvo vacía.

## Siguientes mejoras y criterios de aceptación

1. **Menús de varias semanas.** El copiado actual conserva una sola versión por día de la semana. Mostrar una vista previa del ciclo y conservar la secuencia completa. Probar dos lunes con recetas distintas.
2. **Recuperación del formulario.** Conservar el borrador al rotar la pantalla y al volver desde el selector de fechas. Verificar nombre, fechas y días tras cada cambio.
3. **Accesibilidad.** Probar con TalkBack y texto al 200 %. Cada acción de eliminación debe identificar la plantilla y las acciones de la barra deben seguir accesibles en pantallas estrechas.
