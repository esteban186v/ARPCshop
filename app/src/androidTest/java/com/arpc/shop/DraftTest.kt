package com.arpc.shop

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class DraftTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun menuSurvivesRecreation() {
        compose.onNodeWithTag("bottom-nav-menus").performClick()
        compose.onNode(hasContentDescription("Crear men\u00fa", substring = true)).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Borrador")
        compose.onNodeWithText("Lunes").performScrollTo().performClick()
        compose.onNodeWithText("Semana Siguiente").performScrollTo().performClick()
        val start = compose.onNodeWithText("Inicio \u00b7", substring = true)
            .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Borrador").assertExists()
        compose.onNodeWithText(start).assertExists()
        compose.onNodeWithText("Lunes").assertIsNotSelected()
    }
}
