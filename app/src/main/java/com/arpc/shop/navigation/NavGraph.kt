package com.arpc.shop.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.arpc.shop.features.home.HomeScreen
import com.arpc.shop.features.planificador.MenuFormScreen
import com.arpc.shop.features.planificador.MenuListScreen
import com.arpc.shop.features.planificador.detail.MenuDetailScreen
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
    data object Templates : Screen()
    data class MenuForm(val templateId: Long? = null) : Screen()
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
                    currentScreen = Screen.MenuForm()
                }
            )
        }
        is Screen.Templates -> {
            com.arpc.shop.features.planificador.template.TemplateListScreen(
                onBackClick = { currentScreen = Screen.MenuList },
                onTemplateClick = { currentScreen = Screen.MenuForm(it) }
            )
        }
        is Screen.MenuForm -> {
            MenuFormScreen(
                templateId = screen.templateId,
                onBackClick = {
                    currentScreen = if (screen.templateId == null) Screen.MenuList else Screen.Templates
                },
                onSaved = {
                    currentScreen = Screen.MenuList
                }
            )
        }
        is Screen.MenuDetail -> {
            MenuDetailScreen(
                menuId = screen.menuId,
                onBackClick = {
                    currentScreen = Screen.MenuList
                },
                onRecipeClick = { recipeId ->
                    currentScreen = Screen.RecipeDetail(recipeId)
                },
                onNavigateToRecipesList = {
                    currentScreen = Screen.RecipeList
                },
                onNavigateToTemplates = {
                    currentScreen = Screen.Templates
                }
            )
        }
    }
}
