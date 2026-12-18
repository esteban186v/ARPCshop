package com.arpc.shop.features.home

import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeWithVariants
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeViewModelTest {

    private class FakeRecipeRepository(
        private val recipesList: List<Recipe>
    ) : RecipeRepository {
        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 1L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {}
        override suspend fun getRecipeById(id: Long): Recipe? = null
        override suspend fun getRecipeFull(id: Long): RecipeFull? = null
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(recipesList)
        override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    @Test
    fun recentRecipes_takesMax5OrderedByUpdatedAtDesc() = runBlocking {
        val recipes = (1..7).map { index ->
            Recipe(
                id = index.toLong(),
                name = "Receta $index",
                category = "almuerzo",
                difficulty = "facil",
                prepTimeMinutes = 20,
                updatedAt = index * 1000L
            )
        }
        val fakeRepo = FakeRecipeRepository(recipes)
        val viewModel = HomeViewModel(fakeRepo, Dispatchers.Unconfined)

        delay(50)

        val recent = viewModel.recentRecipes.value
        assertEquals(5, recent.size)
        assertEquals(7L, recent[0].id)
        assertEquals(6L, recent[1].id)
        assertEquals(5L, recent[2].id)
        assertEquals(4L, recent[3].id)
        assertEquals(3L, recent[4].id)
    }

    @Test
    fun recentRecipes_emptyListReturnsEmpty() = runBlocking {
        val fakeRepo = FakeRecipeRepository(emptyList())
        val viewModel = HomeViewModel(fakeRepo, Dispatchers.Unconfined)

        delay(50)

        val recent = viewModel.recentRecipes.value
        assertEquals(0, recent.size)
    }
}
