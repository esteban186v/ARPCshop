package com.arpc.shop.features.recetario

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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeDetailViewModelTest {

    private class FakeRecipeRepository : RecipeRepository {
        var deletedId: Long? = null
        var recipeFullToReturn: RecipeFull? = null
        var parentRecipeToReturn: Recipe? = null

        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 1L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {
            deletedId = id
        }
        override suspend fun getRecipeById(id: Long): Recipe? = parentRecipeToReturn
        override suspend fun getRecipeFull(id: Long): RecipeFull? = recipeFullToReturn
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(emptyList())
        override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    @Test
    fun loadRecipe_loadsFullRecipeAndParentIfVariant() = runBlocking {
        val fakeRepo = FakeRecipeRepository()
        val original = Recipe(id = 1L, name = "Pizza Base", category = "cena", difficulty = "facil", prepTimeMinutes = 30)
        val variant = Recipe(id = 2L, name = "Pizza Napolitana", category = "cena", difficulty = "facil", prepTimeMinutes = 35, originalRecipeId = 1L)
        val fullVariant = RecipeFull(recipe = variant, ingredients = emptyList(), steps = emptyList())

        fakeRepo.recipeFullToReturn = fullVariant
        fakeRepo.parentRecipeToReturn = original

        val viewModel = RecipeDetailViewModel(fakeRepo, Dispatchers.Unconfined)
        viewModel.loadRecipe(2L)
        delay(50)

        assertNotNull(viewModel.recipeFull.value)
        assertEquals("Pizza Napolitana", viewModel.recipeFull.value?.recipe?.name)
        assertNotNull(viewModel.parentRecipe.value)
        assertEquals("Pizza Base", viewModel.parentRecipe.value?.name)
    }

    @Test
    fun deleteRecipe_invokesRepositoryDeleteAndTriggersCallback() = runBlocking {
        val fakeRepo = FakeRecipeRepository()
        val recipe = Recipe(id = 10L, name = "Empanadas", category = "cena", difficulty = "facil", prepTimeMinutes = 45)
        fakeRepo.recipeFullToReturn = RecipeFull(recipe = recipe, ingredients = emptyList(), steps = emptyList())

        val viewModel = RecipeDetailViewModel(fakeRepo, Dispatchers.Unconfined)
        viewModel.loadRecipe(10L)
        delay(50)

        var callbackCalled = false
        viewModel.deleteRecipe {
            callbackCalled = true
        }
        delay(50)

        assertEquals(10L, fakeRepo.deletedId)
        assertTrue(callbackCalled)
    }
}
