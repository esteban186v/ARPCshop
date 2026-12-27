package com.arpc.shop.features.planificador.detail

import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.MenuMealWithRecipe
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDetailScreen(
    menuId: Long,
    viewModel: MenuDetailViewModel = koinViewModel(key = "detail-$menuId", parameters = { parametersOf(menuId) }),
    onBackClick: () -> Unit,
    onRecipeClick: (Long) -> Unit,
    onNavigateToRecipesList: () -> Unit,
    onNavigateToTemplates: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val recipes by viewModel.allRecipes.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("EEEE, dd MMM yyyy", Locale.forLanguageTag("es-ES")) }

    var selectedMealForPicker by remember { mutableStateOf<MenuMealWithRecipe?>(null) }

    selectedMealForPicker?.let { mealWithRecipe ->
        RecipePickerDialog(
            mealType = mealWithRecipe.meal.mealType,
            recipes = recipes,
            onRecipeSelected = { recipeId ->
                viewModel.assignRecipe(mealWithRecipe.meal.id, recipeId)
                selectedMealForPicker = null
            },
            onDismiss = { selectedMealForPicker = null },
            onNavigateToRecipesList = onNavigateToRecipesList
        )
    }

    val messages = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showSave by remember { mutableStateOf(false) }
    if (showSave) {
        com.arpc.shop.features.planificador.template.SaveAsTemplateDialog(
            initialName = uiState.menu?.name.orEmpty(),
            onDismiss = { showSave = false },
            onSave = { name ->
                showSave = false
                scope.launch {
                    val saved = runCatching { viewModel.saveAsTemplate(name) }.getOrDefault(0L)
                    messages.showSnackbar(if (saved > 0) "Plantilla guardada" else "No se pudo guardar la plantilla")
                }
            }
        )
    }
    Scaffold(
        snackbarHost = { SnackbarHost(messages) },
        topBar = {
            TopAppBar(
                title = { Text(uiState.menu?.name ?: "Detalle de Menú") },
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones de plantillas")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Guardar como plantilla") },
                            enabled = uiState.menu != null,
                            onClick = { expanded = false; showSave = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Plantillas") },
                            onClick = { expanded = false; onNavigateToTemplates() }
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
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
        ) {
            // Alert Banner (AC-14)
            if (uiState.daysWithoutRecipes > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alerta",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Hay ${uiState.daysWithoutRecipes} día(s) sin recetas asignadas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            if (uiState.days.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Este menú no tiene días configurados.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.days, key = { it.day.id }) { dayWithMeals ->
                        MenuDayCard(
                            dayWithMeals = dayWithMeals,
                            dateFormatter = dateFormatter,
                            preparations = uiState.preparations,
                            onMealClick = { meal -> selectedMealForPicker = meal },
                            onClearRecipe = { mealId -> viewModel.clearRecipe(mealId) },
                            onRecipeClick = onRecipeClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MenuDayCard(
    dayWithMeals: MenuDayWithMeals,
    dateFormatter: SimpleDateFormat,
    preparations: Map<Long, com.arpc.shop.core.database.Preparation>,
    onMealClick: (MenuMealWithRecipe) -> Unit,
    onClearRecipe: (Long) -> Unit,
    onRecipeClick: (Long) -> Unit
) {
    val dateStr = dateFormatter.format(Date(dayWithMeals.day.date))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = dateStr.replaceFirstChar { it.titlecase() },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            dayWithMeals.meals.forEach { mealWithRecipe ->
                val mealId = mealWithRecipe.meal.id
                val recipe = mealWithRecipe.recipe
                val prep = preparations[mealId]
                val isConfirmed = prep?.confirmed == true

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mealWithRecipe.meal.mealType.replaceFirstChar { it.titlecase() },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                if (recipe != null) {
                                    Text(
                                        text = recipe.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.clickable { onRecipeClick(recipe.id) },
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = "Sin asignar",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.clickable { onMealClick(mealWithRecipe) }
                                    )
                                }
                                Text(
                                    text = if (isConfirmed) "Preparación confirmada en Inicio" else "Pendiente de confirmar en Inicio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (recipe != null) {
                                IconButton(onClick = { onMealClick(mealWithRecipe) }) {
                                    Text("Cambiar", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onClearRecipe(mealId) }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Quitar receta",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else {
                                OutlinedButton(onClick = { onMealClick(mealWithRecipe) }) {
                                    Text("Asignar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
