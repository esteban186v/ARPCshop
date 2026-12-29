package com.arpc.shop.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arpc.shop.features.compras.InventoryScreen
import com.arpc.shop.features.compras.ShoppingListScreen
import com.arpc.shop.features.home.HomeScreen
import com.arpc.shop.features.planificador.MenuFormScreen
import com.arpc.shop.features.planificador.MenuListScreen
import com.arpc.shop.features.planificador.detail.MenuDetailScreen
import com.arpc.shop.features.planificador.template.TemplateListScreen
import com.arpc.shop.features.recetario.RecipeDetailScreen
import com.arpc.shop.features.recetario.RecipeListScreen
import com.arpc.shop.features.recetario.form.RecipeFormMode
import com.arpc.shop.features.recetario.form.RecipeFormScreen
import com.arpc.shop.features.recetario.importing.ImportHelpScreen
import com.arpc.shop.features.recetario.importing.RecipeImportScreen
import kotlinx.coroutines.launch

private enum class Section(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Inicio", Icons.Default.Home),
    Recipes("recipes", "Recetas", Icons.AutoMirrored.Filled.List),
    Menus("menus", "Planificador", Icons.Default.DateRange),
    Shopping("shopping", "Compras", Icons.Default.ShoppingCart)
}

private val idArgument = listOf(navArgument("id") { type = NavType.LongType })

@Composable
fun NavGraph() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: Section.Home.route
    val current = Section.entries.firstOrNull { it.route == route.substringBefore('/') } ?: Section.Home

    fun go(path: String) {
        nav.navigate(path) { launchSingleTop = true }
    }
    fun back() {
        if (nav.previousBackStackEntry != null) nav.popBackStack()
    }
    fun section(target: Section) {
        if (route == target.route) return
        if (target == Section.Home || target == current) {
            if (nav.popBackStack(target.route, inclusive = false)) return
        }
        go(target.route)
    }
    fun recipe(id: Long) = go("recipes/detail/$id")
    fun finishMenu() {
        if (!nav.popBackStack(Section.Menus.route, inclusive = false)) {
            nav.navigate(Section.Menus.route) { popUpTo(Section.Home.route) }
        }
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                Section.entries.forEach { item ->
                    NavigationBarItem(
                        modifier = Modifier.testTag("bottom-nav-${item.route}"),
                        selected = item == current,
                        onClick = { section(item) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Section.Home.route,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            composable(Section.Home.route) {
                HomeScreen(
                    onRecipeClick = ::recipe,
                    onNavigateToRecipesList = { go(Section.Recipes.route) },
                    onNavigateToMenuList = { go(Section.Menus.route) },
                    onNavigateToInventory = { go("inventory") }
                )
            }
            composable(Section.Recipes.route) {
                RecipeListScreen(
                    onBackClick = ::back,
                    onRecipeClick = ::recipe,
                    onAddRecipeClick = { go("recipes/new") },
                    onImportClick = { go("recipes/import") }
                )
            }
            composable("recipes/detail/{id}", idArgument) { destination ->
                val scope = rememberCoroutineScope()
                RecipeDetailScreen(
                    recipeId = requireNotNull(destination.arguments).getLong("id"),
                    onBackClick = ::back,
                    onEditClick = { go("recipes/edit/$it") },
                    onCreateVariantClick = { go("recipes/variant/$it") },
                    onDeleted = { scope.launch { if (nav.currentBackStackEntry == destination) back() } }
                )
            }
            composable("recipes/new") {
                RecipeEditor(RecipeFormMode.Create, ::back)
            }
            composable("recipes/edit/{id}", idArgument) {
                RecipeEditor(RecipeFormMode.Edit(requireNotNull(it.arguments).getLong("id")), ::back)
            }
            composable("recipes/variant/{id}", idArgument) {
                RecipeEditor(RecipeFormMode.Variant(requireNotNull(it.arguments).getLong("id")), ::back)
            }
            composable("recipes/import") {
                RecipeImportScreen(
                    onBackClick = ::back,
                    onNavigateToDetail = ::recipe,
                    onNavigateToHelp = { go("recipes/import/help") }
                )
            }
            composable("recipes/import/help") { ImportHelpScreen(onBackClick = ::back) }
            composable(Section.Menus.route) {
                MenuListScreen(
                    onBackClick = ::back,
                    onMenuClick = { go("menus/detail/$it") },
                    onCreateMenuClick = { go("menus/new") }
                )
            }
            composable("templates") {
                TemplateListScreen(onBackClick = ::back, onTemplateClick = { go("templates/new/$it") })
            }
            composable("menus/new") {
                MenuFormScreen(onBackClick = ::back, onSaved = ::finishMenu)
            }
            composable("templates/new/{id}", idArgument) {
                MenuFormScreen(
                    templateId = requireNotNull(it.arguments).getLong("id"),
                    onBackClick = ::back,
                    onSaved = ::finishMenu
                )
            }
            composable("menus/detail/{id}", idArgument) {
                MenuDetailScreen(
                    menuId = requireNotNull(it.arguments).getLong("id"),
                    onBackClick = ::back,
                    onRecipeClick = ::recipe,
                    onNavigateToRecipesList = { go(Section.Recipes.route) },
                    onNavigateToTemplates = { go("templates") }
                )
            }
            composable(Section.Shopping.route) {
                ShoppingListScreen(
                    onBackClick = ::back,
                    onNavigateToInventory = { go("inventory") }
                )
            }
            composable("inventory") {
                InventoryScreen(onBackClick = ::back)
            }
        }
    }
}

@Composable
private fun RecipeEditor(mode: RecipeFormMode, back: () -> Unit) {
    val scope = rememberCoroutineScope()
    RecipeFormScreen(mode = mode, onBackClick = back, onSaved = { scope.launch { back() } })
}
