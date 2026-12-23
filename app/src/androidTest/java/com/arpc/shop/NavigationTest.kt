package com.arpc.shop

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun tab(route: String) {
        compose.onNodeWithTag("bottom-nav-$route").performClick()
        compose.onNodeWithTag("bottom-nav-$route").assertIsSelected()
    }

    private fun systemBack() {
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    @Test fun tabsAndBackFollowHistory() {
        tab("recipes")
        compose.onNodeWithContentDescription("Importar Receta").performClick()
        compose.onNodeWithText("Ver ayuda / estructura tipo").performClick()
        compose.onNodeWithText("Estructura Tipo de Receta").assertExists()
        systemBack()
        compose.onNodeWithText("Importar Receta").assertExists()
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Recetario").assertExists()

        tab("menus")
        compose.onNodeWithText("Men\u00fas").assertExists()
        tab("shopping")
        compose.onNodeWithText("Lista de Compras y Precios").assertExists()
        tab("home")
        compose.onNodeWithText("Bienvenido a ARPCshop").assertExists()
    }

    @Test fun switchingSectionsPreservesMenuDraft() {
        tab("menus")
        compose.onNode(hasContentDescription("Crear men\u00fa", substring = true)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Cena de jueves")
        tab("recipes")
        compose.onNodeWithContentDescription("Volver").performClick()
        compose.onNodeWithText("Cena de jueves").assertExists()
        tab("home")
        compose.onNodeWithText("Bienvenido a ARPCshop").assertExists()
    }
}
