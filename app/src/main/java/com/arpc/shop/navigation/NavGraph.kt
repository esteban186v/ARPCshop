package com.arpc.shop.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.arpc.shop.features.home.HomeScreen
import com.arpc.shop.features.recetario.RecipeDetailScreen
import com.arpc.shop.features.recetario.RecipeListScreen

sealed class Screen {
    data object Home : Screen()
    data object RecipeList : Screen()
    data class RecipeDetail(val recipeId: Long) : Screen()
    data object RecipeForm : Screen()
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
                }
            )
        }
        is Screen.RecipeList -> {
            RecipeListScreen(
                onRecipeClick = { recipeId ->
                    currentScreen = Screen.RecipeDetail(recipeId)
                },
                onAddRecipeClick = {
                    currentScreen = Screen.RecipeForm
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
                    // Form in C-GEM-0006
                },
                onCreateVariantClick = { recipeId ->
                    // Form in C-GEM-0006
                },
                onDeleted = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.RecipeForm -> {
            currentScreen = Screen.RecipeList
        }
    }
}
