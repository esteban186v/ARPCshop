#!/usr/bin/env python3
"""
Prototipo de Parsing Ligero de Archivos .docx vía ZIP+XML.
Proyecto ARPCshop - Módulo Recetario (SPEC-001)

Este script abre un archivo .docx como un archivo ZIP comprimido, lee la entrada
'word/document.xml' y extrae el texto plano contenido en los elementos <w:p> (párrafos)
y <w:t> (texto) sin depender de librerías externas pesadas.
"""

import sys
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path

def extract_text_from_docx(docx_path: str) -> str:
    path = Path(docx_path)
    if not path.exists():
        raise FileNotFoundError(f"El archivo no existe en la ruta: {docx_path}")

    if not zipfile.is_zipfile(docx_path):
        raise ValueError(f"El archivo no es un archivo ZIP/.docx válido: {docx_path}")

    with zipfile.ZipFile(docx_path, 'r') as zip_ref:
        if 'word/document.xml' not in zip_ref.namelist():
            raise ValueError("El archivo no contiene 'word/document.xml'. No es un documento Word OOXML válido.")
        
        xml_content = zip_ref.read('word/document.xml')

    try:
        root = ET.fromstring(xml_content)
    except ET.ParseError as pe:
        raise ValueError(f"Error al parsear el XML interno 'word/document.xml': {pe}")

    namespaces = {'w': 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'}

    paragraphs = []
    # Recorrer cada párrafo <w:p>
    for p_elem in root.findall('.//w:p', namespaces):
        # Concatenar todos los nodos de texto <w:t> dentro del párrafo
        text_nodes = p_elem.findall('.//w:t', namespaces)
        text_pieces = [t.text for t in text_nodes if t.text]
        paragraph_text = "".join(text_pieces).strip()
        if paragraph_text:
            paragraphs.append(paragraph_text)

    return "\n".join(paragraphs)

def main():
    if len(sys.argv) < 2:
        print("Uso: python scripts/prototipo_parsing.py <ruta_al_archivo.docx>")
        sys.exit(1)

    docx_path = sys.argv[1]
    try:
        extracted_text = extract_text_from_docx(docx_path)
        print("=== TEXTO EXTRAÍDO EXITOSAMENTE DE .DOCX ===")
        print(extracted_text)
        print("============================================")
    except Exception as e:
        print(f"ERROR DE PARSING: {e}", file=sys.stderr)
        sys.exit(1)

if __name__ == "__main__":
    main()
