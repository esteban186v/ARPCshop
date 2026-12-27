package com.arpc.shop.features.recetario.form

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientCategory

val COMMON_UNITS = listOf(
    "g", "kg", "ml", "l",
    "taza", "tazas",
    "cucharada", "cucharadas",
    "cucharadita", "cucharaditas",
    "unidad", "unidades",
    "pizca", "diente", "dientes",
    "al gusto", "fetas", "lata", "sobre", "paquete"
)

@Composable
fun IngredientSelectorDialog(
    availableIngredients: List<Ingredient>,
    availableCategories: List<IngredientCategory>,
    onDismiss: () -> Unit,
    onIngredientAdded: (ingredientId: Long, name: String, quantity: String, unit: String) -> Unit,
    onCreateInlineIngredient: (name: String, categoryId: Long?, onCreated: (Long, String) -> Unit) -> Unit,
    onCreateInlineCategory: (name: String, onCategoryCreated: (Long) -> Unit) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedIngredientForQuantity by remember { mutableStateOf<Ingredient?>(null) }
    var showNewIngredientDialog by remember { mutableStateOf(false) }

    val filteredIngredients = remember(searchQuery, availableIngredients) {
        if (searchQuery.isBlank()) {
            availableIngredients
        } else {
            availableIngredients.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    if (selectedIngredientForQuantity != null) {
        QuantityAndUnitDialog(
            ingredient = selectedIngredientForQuantity!!,
            onDismiss = { selectedIngredientForQuantity = null },
            onConfirm = { quantity, unit ->
                val ing = selectedIngredientForQuantity!!
                onIngredientAdded(ing.id, ing.name, quantity, unit)
                selectedIngredientForQuantity = null
                onDismiss()
            }
        )
    } else if (showNewIngredientDialog) {
        NewIngredientDialog(
            availableCategories = availableCategories,
            onDismiss = { showNewIngredientDialog = false },
            onCreateIngredient = { name, categoryId ->
                onCreateInlineIngredient(name, categoryId) { newId, newName ->
                    showNewIngredientDialog = false
                    selectedIngredientForQuantity = Ingredient(id = newId, name = newName, categoryId = categoryId)
                }
            },
            onCreateCategory = onCreateInlineCategory
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Seleccionar Ingrediente") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Buscar ingrediente") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showNewIngredientDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(start = 4.dp))
                        Text("Crear nuevo ingrediente")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (filteredIngredients.isEmpty()) {
                        Text(
                            text = "No se encontraron ingredientes.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(filteredIngredients, key = { it.id }) { ingredient ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedIngredientForQuantity = ingredient },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Text(
                                        text = ingredient.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuantityAndUnitDialog(
    ingredient: Ingredient,
    onDismiss: () -> Unit,
    onConfirm: (quantity: String, unit: String) -> Unit
) {
    var quantity by remember { mutableStateOf("") }
    var unitInput by remember { mutableStateOf("g") }
    var isExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val filteredUnits = remember(unitInput) {
        if (unitInput.isBlank()) {
            COMMON_UNITS
        } else {
            COMMON_UNITS.filter { it.contains(unitInput.trim(), ignoreCase = true) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ingredient.name) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Indica la cantidad y unidad para la receta:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = {
                            quantity = it
                            error = null
                        },
                        label = { Text("Cantidad *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = isExpanded,
                        onExpandedChange = { isExpanded = !isExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = unitInput,
                            onValueChange = {
                                unitInput = it
                                isExpanded = true
                                error = null
                            },
                            label = { Text("Unidad *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable),
                            singleLine = true
                        )

                        if (filteredUnits.isNotEmpty()) {
                            ExposedDropdownMenu(
                                expanded = isExpanded,
                                onDismissRequest = { isExpanded = false }
                            ) {
                                filteredUnits.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            unitInput = option
                                            isExpanded = false
                                            error = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qTrim = quantity.trim()
                    val uTrim = unitInput.trim().lowercase()
                    if (qTrim.isBlank()) {
                        error = "La cantidad no puede estar vacía"
                        return@Button
                    }
                    if (uTrim.isBlank()) {
                        error = "La unidad no puede estar vacía"
                        return@Button
                    }
                    val validUnit = COMMON_UNITS.firstOrNull { it.equals(uTrim, ignoreCase = true) }
                    if (validUnit == null) {
                        error = "Unidad no válida. Elige una del catálogo."
                        return@Button
                    }
                    onConfirm(qTrim, validUnit)
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
