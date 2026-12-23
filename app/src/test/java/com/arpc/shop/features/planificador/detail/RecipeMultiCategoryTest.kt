package com.arpc.shop.features.planificador.detail

import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.categorySet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeMultiCategoryTest {
    @Test
    fun legacyAndMultiCategoryRecipesMatchEveryAssignedMealType() {
        val recipe = Recipe(
            id = 1,
            name = "Tortilla",
            category = "desayuno,cena",
            difficulty = "facil",
            prepTimeMinutes = 20
        )

        assertEquals(setOf("desayuno", "cena"), recipe.categorySet())
        assertEquals(listOf(recipe), filterRecipesForMeal(listOf(recipe), "desayuno"))
        assertEquals(listOf(recipe), filterRecipesForMeal(listOf(recipe), "cena"))
        assertTrue(filterRecipesForMeal(listOf(recipe), "postre").isEmpty())
    }
}
