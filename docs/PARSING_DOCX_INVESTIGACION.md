# Informe de Investigación: Parsing Ligero de Archivos .docx en Android (ZIP + XML)

## 1. Introducción y Objetivo

El objetivo de esta investigación es validar e implementar un mecanismo de importación de recetas desde archivos Microsoft Word (`.docx`) en **Android** de forma ultraligera, sin incluir librerías de terceros pesadas (como Apache POI o Aspose Words) que incrementan significativamente el tamaño del APK y consumen excesiva memoria RAM.

Basándonos en la Decisión Cerrada **D-1** de la arquitectura del proyecto, la técnica elegida es la inspección directa del contenedor **ZIP** y el parsing mediante **XML Pull Parser** del archivo interno `word/document.xml`.

---

## 2. Estructura Interna de un Archivo .docx (Formato Office Open XML)

Un archivo `.docx` es un paquete comprimido en formato **ZIP** estandarizado bajo el estándar **ECMA-376 / ISO/IEC 29500 (Office Open XML / OOXML)**.

Al descomprimir un archivo `.docx`, se obtiene la siguiente jerarquía de archivos:

```text
archivo.docx (Contenedor ZIP)
├── [Content_Types].xml         # Define los tipos MIME de las partes del paquete
├── _rels/
│   └── .rels                   # Relaciones de alto nivel del documento
└── word/
    ├── document.xml            # CONTENIDO PRINCIPAL DEL DOCUMENTO (Texto y estructura)
    ├── styles.xml              # Estilos de formato (fuentes, tamaños)
    └── _rels/
        └── document.xml.rels   # Relaciones del documento (imágenes, fuentes externas)
```

---

## 3. Organización de `word/document.xml`

El archivo `word/document.xml` utiliza el espacio de nombres (namespace) de **WordprocessingML**:

```xml
http://schemas.openxmlformats.org/wordprocessingml/2006/main
```

### Nodos Fundamentales de Texto

- **`<w:document>`**: Nodo raíz del documento Word.
- **`<w:body>`**: Cuerpo del documento que contiene todos los párrafos y elementos.
- **`<w:p>` (Paragraph)**: Representa un párrafo de texto.
- **`<w:r>` (Run)**: Representa una secuencia continua de texto con las mismas propiedades de formato dentro de un párrafo.
- **`<w:t>` (Text)**: Contiene la cadena de texto real visible.

### Ejemplo de Estructura XML Típica

```xml
<w:p>
  <w:r>
    <w:rPr><w:b/></w:rPr>
    <w:t>NOMBRE:</w:t>
  </w:r>
  <w:r>
    <w:t xml:space="preserve"> Tortilla Española</w:t>
  </w:r>
</w:p>
```

---

## 4. Extracción de Texto en Android sin Librerías Pesadas

Para extraer el texto en Android/Kotlin se utilizan exclusivamente APIs estándar incluidas en la plataforma Android (Java/Android SDK):

1. **`java.util.zip.ZipInputStream`**:
   - Permite iterar por las entradas del archivo ZIP y obtener el `InputStream` directamente de `word/document.xml`.
2. **`org.xmlpull.v1.XmlPullParser`** (o `android.util.Xml`):
   - Parser basado en eventos (*pull parser*) nativo y altamente eficiente en memoria para sistemas embebidos como Android.

---

## 5. Limitaciones Conocidas

1. **Formato enriquecido (Negrita, Cursiva, Colores):**
   - Se ignora todo el etiquetado de estilo (`<w:rPr>`). Solo se extrae el contenido textual puro de `<w:t>`.
2. **Imágenes y Gráficos:**
   - Se ignoran por completo (no se procesan nodos de imagen `<w:drawing>` o `<v:shape>`).
3. **Tablas (`<w:tbl>`):**
   - El texto dentro de las celdas de las tablas (`<w:tc>`) se encuentra contenido dentro de párrafos `<w:p>`, por lo que el texto se concatenará de forma secuencial.

---

## 6. Compatibilidad y Desempeño en Android

| Componente API | Disponibilidad en SDK Android | Impacto en Tamaño APK | Impacto en Memoria |
|---|---|---|---|
| `java.util.zip.ZipInputStream` | Nivel de API 1+ (Java estándar) | 0 KB | Mínimo (streaming en memoria) |
| `org.xmlpull.v1.XmlPullParser` | Nivel de API 1+ (Android nativo) | 0 KB | Ultraligero (parser de eventos sin árbol DOM) |
| Apache POI (Alternativa rechazada) | Requiere librería externa | +15 MB | Elevado (DOM en RAM) |

---

## 7. Recomendación Final de Implementación

Se confirma que el enfoque **ZIP + XmlPullParser** es la solución óptima para ARPCshop. Es 100% compatible con todas las versiones de Android (minSdk 26), no agrega dependencias al proyecto, y procesa archivos `.docx` en cuestión de milisegundos.
