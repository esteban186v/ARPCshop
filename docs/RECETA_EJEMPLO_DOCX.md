# Guía para Crear Archivos de Receta en Word (.docx)

Esta guía explica paso a paso cómo crear un archivo Word (`.docx`) compatible con el importador automático de **ARPCshop**.

---

## Pasos para Crear el Archivo en Microsoft Word

1. **Abrir un documento en blanco:**
   - Inicia Microsoft Word (o Google Docs / LibreOffice Writer) y crea un documento nuevo en blanco.

2. **Escribir el contenido siguiendo la estructura estándar:**
   - Copia o redacta la receta utilizando únicamente texto plano respetando las palabras clave:

```text
NOMBRE: Milanesas de Pollo con Ensalada
CATEGORIA: almuerzo
DIFICULTAD: facil
TIEMPO: 30

INGREDIENTES:
- 500 g Supremas de pollo
- 2 unidades Huevos
- 200 g Pan rallado
- 1 diente Ajo
- Perejil picado
- Sal y pimienta a gusto

PASOS:
1. Cortar las supremas de pollo en milanesas finas.
2. Batir los huevos en un plato hondo junto con el ajo y perejil picados, sal y pimienta.
3. Pasar las milanesas por el huevo batido y luego empanar presionando bien con el pan rallado.
4. Cocinar en horno precalentado a 200°C con un hilo de aceite durante 20 minutos girándolas a la mitad.
```

3. **Restricciones importantes de formato:**
   - ⚠️ **NO utilices tablas.**
   - ⚠️ **NO agregues imágenes o gráficos.**
   - ⚠️ **NO agregues encabezados o pies de página.**
   - ⚠️ Usar viñetas sencillas (`-`) para los ingredientes y lista numerada estándar (`1.`, `2.`) para los pasos.

4. **Guardar el archivo:**
   - Ve a `Archivo > Guardar como...`
   - Elige el tipo de archivo **Documento de Word (*.docx)**.
   - Guarda el archivo en el almacenamiento local de tu teléfono o servicio en la nube para seleccionarlo desde ARPCshop.

---

## Nota Técnica sobre la Importación de .docx

El motor de importación de ARPCshop utiliza una técnica de lectura ligera que extrae directamente los párrafos de texto dentro de la estructura XML del archivo `.docx` (sin requerir librerías pesadas como Apache POI). Por esta razón, todo el texto plano escrito en párrafos estándar será interpretado con la máxima velocidad y precisión.
