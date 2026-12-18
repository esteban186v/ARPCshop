package com.arpc.shop.core.repository

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientCategory
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeIngredient
import com.arpc.shop.core.database.RecipeIngredientWithDetails
import com.arpc.shop.core.database.RecipeStep
import com.arpc.shop.core.database.RecipeWithVariants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RecipeRepositoryTest {

    @Test
    fun createRecipeModel_propertiesSetCorrectly() {
        val recipe = Recipe(
            id = 1L,
            name = "Milanesas con Papas",
            category = "almuerzo",
            difficulty = "facil",
            prepTimeMinutes = 30
        )

        assertEquals(1L, recipe.id)
        assertEquals("Milanesas con Papas", recipe.name)
        assertEquals("almuerzo", recipe.category)
        assertEquals("facil", recipe.difficulty)
        assertEquals(30, recipe.prepTimeMinutes)
        assertNull(recipe.originalRecipeId)
    }

    @Test
    fun recipeWithVariants_groupsVariantsCorrectly() {
        val original = Recipe(id = 1L, name = "Pizza Base", category = "cena", difficulty = "facil", prepTimeMinutes = 40)
        val variant1 = Recipe(id = 2L, name = "Pizza Napolitana", category = "cena", difficulty = "facil", prepTimeMinutes = 45, originalRecipeId = 1L)
        val variant2 = Recipe(id = 3L, name = "Pizza Fugazzeta", category = "cena", difficulty = "medio", prepTimeMinutes = 50, originalRecipeId = 1L)

        val recipeWithVariants = RecipeWithVariants(
            recipe = original,
            variants = listOf(variant1, variant2)
        )

        assertEquals("Pizza Base", recipeWithVariants.recipe.name)
        assertEquals(2, recipeWithVariants.variants.size)
        assertEquals(1L, recipeWithVariants.variants[0].originalRecipeId)
        assertEquals(1L, recipeWithVariants.variants[1].originalRecipeId)
    }

    @Test
    fun recipeFull_includesIngredientsAndSteps() {
        val recipe = Recipe(id = 10L, name = "Ensalada Cesar", category = "almuerzo", difficulty = "facil", prepTimeMinutes = 15)
        val category = IngredientCategory(id = 1L, name = "Verduras")
        val ingredient = Ingredient(id = 100L, name = "Lechuga", categoryId = category.id)
        val recipeIngredient = RecipeIngredient(id = 1000L, recipeId = 10L, ingredientId = 100L, quantity = "200", unit = "g")
        val step = RecipeStep(id = 50L, recipeId = 10L, orderIndex = 1, text = "Lavar la lechuga y trocear.")

        val recipeFull = RecipeFull(
            recipe = recipe,
            ingredients = listOf(
                RecipeIngredientWithDetails(
                    recipeIngredient = recipeIngredient,
                    ingredient = ingredient
                )
            ),
            steps = listOf(step)
        )

        assertEquals(10L, recipeFull.recipe.id)
        assertEquals(1, recipeFull.ingredients.size)
        assertEquals("Lechuga", recipeFull.ingredients[0].ingredient.name)
        assertEquals("200", recipeFull.ingredients[0].recipeIngredient.quantity)
        assertEquals("g", recipeFull.ingredients[0].recipeIngredient.unit)
        assertEquals(1, recipeFull.steps.size)
        assertEquals("Lavar la lechuga y trocear.", recipeFull.steps[0].text)
    }
}
