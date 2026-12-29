package com.arpc.shop.features.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.displayCategories
import com.arpc.shop.core.ui.fmtQty
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    stockViewModel: HomeStockViewModel = koinViewModel(),
    onRecipeClick: (Long) -> Unit,
    onNavigateToRecipesList: () -> Unit,
    onNavigateToMenuList: () -> Unit,
    onNavigateToInventory: () -> Unit = {}
) {
    val recentRecipes by viewModel.recentRecipes.collectAsState()
    val todayPreparations by viewModel.todayPreparations.collectAsState()
    val stockState by stockViewModel.uiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshToday()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ARPCshop") },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Bienvenido a ARPCshop",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section: Preparaciones de hoy
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Preparaciones de hoy",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (todayPreparations.isEmpty()) {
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
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "No hay preparaciones planificadas para hoy.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = onNavigateToMenuList) {
                                Text("Ir al planificador")
                            }
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        todayPreparations.forEach { item ->
                            TodayPreparationItem(
                                item = item,
                                onTogglePreparation = { mealId, confirmed ->
                                    viewModel.togglePreparation(mealId, confirmed)
                                },
                                onRecipeClick = onRecipeClick
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section: Estado real de stock e inventario (se alimenta de Room)
            HomeStockSection(
                state = stockState,
                onNavigateToInventory = onNavigateToInventory
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section: Recetas Recientes
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Recetas recientes",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (recentRecipes.isEmpty()) {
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
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Aún no tienes recetas. ¡Crea tu primera receta!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(recentRecipes, key = { it.id }) { recipe ->
                            RecentRecipeCard(
                                recipe = recipe,
                                onClick = { onRecipeClick(recipe.id) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Navigation Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = onNavigateToRecipesList) {
                    Text("Ir al recetario")
                }
                OutlinedButton(onClick = onNavigateToMenuList) {
                    Text("Planificador")
                }
            }
        }
    }
}

@Composable
fun TodayPreparationItem(
    item: MenuMealWithPreparation,
    onTogglePreparation: (Long, Boolean) -> Unit,
    onRecipeClick: (Long) -> Unit
) {
    val isConfirmed = item.preparation?.confirmed == true
    val recipe = item.recipe

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isConfirmed) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Checkbox(
                    checked = isConfirmed,
                    onCheckedChange = { checked ->
                        onTogglePreparation(item.meal.id, checked)
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = item.meal.mealType.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    if (recipe != null) {
                        Text(
                            text = recipe.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.clickable { onRecipeClick(recipe.id) },
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = "Sin receta asignada",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentRecipeCard(
    recipe: Recipe,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = recipe.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SuggestionChip(
                    onClick = onClick,
                    label = { Text(recipe.displayCategories(), style = MaterialTheme.typography.labelSmall) }
                )
                SuggestionChip(
                    onClick = onClick,
                    label = { Text(recipe.difficulty, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@Composable
private fun HomeStockSection(
    state: HomeStockUiState,
    onNavigateToInventory: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Estado de Stock e Inventario",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when {
                    state.totalItems == 0 -> {
                        Text(
                            text = "Aún no has registrado stock.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Registra lo que tienes en casa para que la lista de compras descuente lo que ya hay. Solo se avisará de stock bajo si configuras un mínimo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    state.alerts.isNotEmpty() -> {
                        Text(
                            text = "Stock por debajo del mínimo configurado:",
                            style = MaterialTheme.typography.titleMedium
                        )
                        state.alerts.forEach { alert ->
                            Text(
                                text = "• " + alert.name + ": " + fmtQty(alert.currentStock, alert.unit) +
                                    " (mínimo: " + fmtQty(alert.minThreshold, alert.unit) + ")",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = "Todo tu stock está por encima de los mínimos configurados.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (state.totalItems > 0 && state.withoutMinimum > 0) {
                    Text(
                        text = state.withoutMinimum.toString() + " ingrediente(s) sin mínimo configurado: no generan alertas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(onClick = onNavigateToInventory) {
                    Text(if (state.totalItems == 0) "Registrar stock" else "Ver inventario")
                }
            }
        }
    }
}
