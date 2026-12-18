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
import org.junit.Assert.assertNull
import org.junit.Test

class RecipeListViewModelTest {

    private class FakeRecipeRepository : RecipeRepository {
        val deletedIds = mutableListOf<Long>()
        val recipesFlow = MutableStateFlow<List<RecipeWithVariants>>(emptyList())

        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 1L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {
            deletedIds.add(id)
        }
        override suspend fun getRecipeById(id: Long): Recipe? = null
        override suspend fun getRecipeFull(id: Long): RecipeFull? = null
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(emptyList())
        override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> = recipesFlow
    }

    @Test
    fun categoryFilter_initialStateIsNull() {
        val fakeRepo = FakeRecipeRepository()
        val viewModel = RecipeListViewModel(fakeRepo, Dispatchers.Unconfined)

        assertNull(viewModel.selectedCategory.value)
    }

    @Test
    fun setCategoryFilter_updatesSelectedCategory() {
        val fakeRepo = FakeRecipeRepository()
        val viewModel = RecipeListViewModel(fakeRepo, Dispatchers.Unconfined)

        viewModel.setCategoryFilter("cena")

        assertEquals("cena", viewModel.selectedCategory.value)
    }

    @Test
    fun deleteRecipe_invokesRepositoryDelete() = runBlocking {
        val fakeRepo = FakeRecipeRepository()
        val viewModel = RecipeListViewModel(fakeRepo, Dispatchers.Unconfined)

        viewModel.deleteRecipe(42L)
        delay(50)

        assertEquals(listOf(42L), fakeRepo.deletedIds)
    }
}
