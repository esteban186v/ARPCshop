package com.arpc.shop.features.recetario.importing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportHelpScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estructura Tipo de Receta") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Formato admitido (.txt y .docx)",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "El archivo debe contener las siguientes secciones con sus palabras clave en mayúsculas:",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Spec Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("• NOMBRE: Nombre de la receta")
                    Text("• CATEGORIA: desayuno | merienda | postre | bebida | almuerzo | cena")
                    Text("• DIFICULTAD: facil | medio | dificil")
                    Text("• TIEMPO: minutos (número entero)")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• INGREDIENTES:")
                    Text("  - [cantidad] [unidad] [nombre]")
                    Text("  - [cantidad] [nombre]")
                    Text("  - [nombre]")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• PASOS:")
                    Text("  1. Texto del paso 1")
                    Text("  2. Texto del paso 2")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Ejemplo de Receta",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = """
                        NOMBRE: Tortilla Española Tradicional
                        CATEGORIA: cena
                        DIFICULTAD: facil
                        TIEMPO: 35

                        INGREDIENTES:
                        - 4 unidades Papas grandes
                        - 6 unidades Huevos
                        - 1 unidad Cebolla mediana
                        - Sal a gusto

                        PASOS:
                        1. Pelar las papas y cebollas en rodajas.
                        2. Freír en aceite de oliva a fuego medio.
                        3. Batir huevos, mezclar con las papas y cocinar.
                    """.trimIndent(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Nota para archivos de Word (.docx)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Al guardar desde Microsoft Word, escribe el texto en párrafos sencillos. Evita insertar tablas, imágenes o marcos de formato.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
