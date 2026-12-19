package com.arpc.shop.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpc.shop.features.home.HomeScreen
import com.arpc.shop.features.planificador.MenuFormScreen
import com.arpc.shop.features.planificador.MenuListScreen
import com.arpc.shop.features.recetario.RecipeDetailScreen
import com.arpc.shop.features.recetario.RecipeListScreen
import com.arpc.shop.features.recetario.form.RecipeFormMode
import com.arpc.shop.features.recetario.form.RecipeFormScreen
import com.arpc.shop.features.recetario.importing.ImportHelpScreen
import com.arpc.shop.features.recetario.importing.RecipeImportScreen

sealed class Screen {
    data object Home : Screen()
    data object RecipeList : Screen()
    data class RecipeDetail(val recipeId: Long) : Screen()
    data class RecipeForm(val mode: RecipeFormMode) : Screen()
    data object RecipeImport : Screen()
    data object ImportHelp : Screen()
    data object MenuList : Screen()
    data object MenuForm : Screen()
    data class MenuDetail(val menuId: Long) : Screen()
}

@Composable
fun NavGraph() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

    when (val screen = currentScreen) {
        is Screen.Home -> {
            HomeScreen(
                onRecipeClick = { recipeId ->
                    currentScreen = Screen.RecipeDetail(recipeId)
                },
                onNavigateToRecipesList = {
                    currentScreen = Screen.RecipeList
                },
                onNavigateToMenuList = {
                    currentScreen = Screen.MenuList
                }
            )
        }
        is Screen.RecipeList -> {
            RecipeListScreen(
                onRecipeClick = { recipeId ->
                    currentScreen = Screen.RecipeDetail(recipeId)
                },
                onAddRecipeClick = {
                    currentScreen = Screen.RecipeForm(RecipeFormMode.Create)
                },
                onImportClick = {
                    currentScreen = Screen.RecipeImport
                }
            )
        }
        is Screen.RecipeDetail -> {
            RecipeDetailScreen(
                recipeId = screen.recipeId,
                onBackClick = {
                    currentScreen = Screen.Home
                },
                onEditClick = { recipeId ->
                    currentScreen = Screen.RecipeForm(RecipeFormMode.Edit(recipeId))
                },
                onCreateVariantClick = { recipeId ->
                    currentScreen = Screen.RecipeForm(RecipeFormMode.Variant(recipeId))
                },
                onDeleted = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.RecipeForm -> {
            RecipeFormScreen(
                mode = screen.mode,
                onBackClick = {
                    currentScreen = Screen.RecipeList
                },
                onSaved = {
                    currentScreen = Screen.RecipeList
                }
            )
        }
        is Screen.RecipeImport -> {
            RecipeImportScreen(
                onBackClick = {
                    currentScreen = Screen.RecipeList
                },
                onNavigateToDetail = { recipeId ->
                    currentScreen = Screen.RecipeDetail(recipeId)
                },
                onNavigateToHelp = {
                    currentScreen = Screen.ImportHelp
                }
            )
        }
        is Screen.ImportHelp -> {
            ImportHelpScreen(
                onBackClick = {
                    currentScreen = Screen.RecipeImport
                }
            )
        }
        is Screen.MenuList -> {
            MenuListScreen(
                onBackClick = {
                    currentScreen = Screen.Home
                },
                onMenuClick = { menuId ->
                    currentScreen = Screen.MenuDetail(menuId)
                },
                onCreateMenuClick = {
                    currentScreen = Screen.MenuForm
                }
            )
        }
        is Screen.MenuForm -> {
            MenuFormScreen(
                onBackClick = {
                    currentScreen = Screen.MenuList
                },
                onSaved = {
                    currentScreen = Screen.MenuList
                }
            )
        }
        is Screen.MenuDetail -> {
            MenuDetailPlaceholderScreen(
                menuId = screen.menuId,
                onBackClick = {
                    currentScreen = Screen.MenuList
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDetailPlaceholderScreen(
    menuId: Long,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Menú ($menuId)") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Detalle del menú y asignación de recetas (Disponible en C-GEM-0011).",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
