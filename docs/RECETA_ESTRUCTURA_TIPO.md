# Estructura Tipo de Archivo para Importación y Exportación de Recetas

Este documento especifica el formato estándar que deben tener los archivos de texto (`.txt`) y documentos de Word (`.docx`) para que la aplicación ARPCshop pueda importarlos y exportarlos correctamente.

---

## 1. Formato General del Archivo

El archivo debe ser de texto plano o un documento Word `.docx` sin formatos complejos (sin tablas, imágenes o encabezados especiales).

Cada sección o campo debe comenzar con su palabra clave correspondiente en mayúsculas seguida de dos puntos (`:`).

---

## 2. Especificación de Campos

### Campos de Cabecera (Obligatorios)

1. **`NOMBRE:`** [Texto libre]
   - Nombre de la receta.
   - Ejemplo: `NOMBRE: Tortilla Española Tradicional`

2. **`CATEGORIA:`** [desayuno | merienda | postre | bebida | almuerzo | cena]
   - Categoría a la que pertenece la receta (coincide exactamente con las categorías admitidas por la app).
   - Ejemplo: `CATEGORIA: cena`

3. **`DIFICULTAD:`** [facil | medio | dificil]
   - Nivel de dificultad de preparación.
   - Ejemplo: `DIFICULTAD: facil`

4. **`TIEMPO:`** [Número entero]
   - Tiempo estimado de preparación expresado en minutos.
   - Ejemplo: `TIEMPO: 35`

---

### Sección de Ingredientes

Encabezado: **`INGREDIENTES:`**

A continuación del encabezado, cada ingrediente se especifica en una nueva línea comenzando con un guión (`-`).

Formatos admitidos:
- `- [cantidad] [unidad] [nombre]`
  - Ejemplo: `- 400 g Papas`
  - Ejemplo: `- 6 unidades Huevos`
- `- [cantidad] [nombre]` (sin unidad explícita)
  - Ejemplo: `- 1 Cebolla mediana`
- `- [nombre]` (sin cantidad ni unidad)
  - Ejemplo: `- Sal a gusto`
  - Ejemplo: `- Aceite de oliva`

---

### Sección de Pasos de Preparación

Encabezado: **`PASOS:`**

A continuación del encabezado, cada paso se especifica en una nueva línea con una lista numerada comenzando por `1.`, `2.`, `3.`, etc.

Formatos admitidos:
- `1. [Texto del paso]`
- `2. [Texto del paso]`

Ejemplo:
```text
1. Pelar las papas y cortarlas en rodajas finas.
2. Calentar abundante aceite de oliva en una sartén y freír las papas a fuego medio.
3. Batir los huevos en un bol grande con una pizca de sal.
```

---

## 3. Reglas de Validación y Manejo de Errores

1. **Campos obligatorios faltantes:**
   - Si falta `NOMBRE`, `CATEGORIA`, `DIFICULTAD`, `TIEMPO`, `INGREDIENTES` o `PASOS`, el importador abortará la importación indicando cuál campo obligatorio falta.

2. **Valores no válidos en `CATEGORIA` o `DIFICULTAD`:**
   - Si `CATEGORIA` no coincide con uno de los 6 valores permitidos (`desayuno`, `merienda`, `postre`, `bebida`, `almuerzo`, `cena`), se rechazará la importación indicando el valor inválido.
   - Si `DIFICULTAD` no coincide con uno de los 3 valores permitidos (`facil`, `medio`, `dificil`), se rechazará la importación.

3. **Formato de `TIEMPO` inválido:**
   - Debe ser un número entero positivo mayor a 0. De lo contrario, se indicará error de formato.

4. **Manejo de ingredientes duplicados:**
   - Si un ingrediente especificado en la receta ya existe en la base de datos local (coincidencia exacta por nombre sin distinción de mayúsculas/minúsculas), la receta se asociará al ingrediente existente sin duplicarlo.

---

## 4. Ejemplo Completo

```text
NOMBRE: Tortilla Española Tradicional
CATEGORIA: cena
DIFICULTAD: facil
TIEMPO: 35

INGREDIENTES:
- 4 unidades Papas grandes
- 6 unidades Huevos
- 1 unidad Cebolla mediana
- 100 ml Aceite de oliva
- Sal a gusto

PASOS:
1. Pelar las papas y la cebolla, y cortarlas en rodajas finas.
2. Freír las papas y la cebolla en una sartén con aceite de oliva a fuego medio hasta que estén tiernas.
3. Escurrir el aceite sobrante y colocar las papas y cebollas en un bol.
4. Batir los huevos con sal, añadir las papas y cebollas, y mezclar bien.
5. Verter la mezcla en una sartén caliente con unas gotas de aceite y cocinar a fuego lento durante 5 minutos por lado.
6. Servir tibia o fría.
```
