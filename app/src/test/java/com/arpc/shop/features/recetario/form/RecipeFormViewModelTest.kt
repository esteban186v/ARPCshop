package com.arpc.shop.features.recetario.form

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientCategory
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeWithVariants
import com.arpc.shop.core.repository.IngredientCategoryRepository
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeFormViewModelTest {

    private class FakeRecipeRepository : RecipeRepository {
        var createdRecipe: Recipe? = null
        var recipeFullToReturn: RecipeFull? = null

        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long {
            createdRecipe = recipe
            return 100L
        }

        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {}
        override suspend fun getRecipeById(id: Long): Recipe? = null
        override suspend fun getRecipeFull(id: Long): RecipeFull? = recipeFullToReturn
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(emptyList())
        override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    private class FakeIngredientRepository : IngredientRepository {
        var createdName: String? = null
        override suspend fun createIngredient(name: String, categoryId: Long?): Long {
            createdName = name
            return 55L
        }
        override suspend fun getByName(name: String): Ingredient? = null
        override suspend fun getById(id: Long): Ingredient? = null
        override fun getAllIngredients(): Flow<List<Ingredient>> = MutableStateFlow(emptyList())
    }

    private class FakeCategoryRepository : IngredientCategoryRepository {
        override suspend fun createCategory(name: String): Long = 10L
        override suspend fun getByName(name: String): IngredientCategory? = null
        override fun getAllCategories(): Flow<List<IngredientCategory>> = MutableStateFlow(emptyList())
    }

    @Test
    fun validateForm_blankFields_returnsErrors() {
        val fakeRepo = FakeRecipeRepository()
        val fakeIngRepo = FakeIngredientRepository()
        val fakeCatRepo = FakeCategoryRepository()

        val viewModel = RecipeFormViewModel(fakeRepo, fakeIngRepo, fakeCatRepo, Dispatchers.Unconfined, Dispatchers.Unconfined)
        viewModel.updateName("")

        val errors = viewModel.validateForm()
        assertTrue(errors.isNotEmpty())
        assertTrue(errors.any { it.contains("nombre", ignoreCase = true) })
    }

    @Test
    fun initForm_variantMode_prefillsOriginalRecipeData() = runBlocking {
        val fakeRepo = FakeRecipeRepository()
        val fakeIngRepo = FakeIngredientRepository()
        val fakeCatRepo = FakeCategoryRepository()

        val original = Recipe(id = 5L, name = "Pasta Frola", category = "postre", difficulty = "facil", prepTimeMinutes = 45)
        fakeRepo.recipeFullToReturn = RecipeFull(recipe = original, ingredients = emptyList(), steps = emptyList())

        val viewModel = RecipeFormViewModel(fakeRepo, fakeIngRepo, fakeCatRepo, Dispatchers.Unconfined)
        viewModel.initForm(RecipeFormMode.Variant(5L))

        delay(50)

        val state = viewModel.uiState.value
        assertEquals("Pasta Frola (variante)", state.name)
        assertEquals(setOf("postre"), state.categories)
        assertEquals(5L, state.originalRecipeId)
    }

    @Test
    fun addIngredient_addsToStateList() {
        val fakeRepo = FakeRecipeRepository()
        val fakeIngRepo = FakeIngredientRepository()
        val fakeCatRepo = FakeCategoryRepository()

        val viewModel = RecipeFormViewModel(fakeRepo, fakeIngRepo, fakeCatRepo, Dispatchers.Unconfined)
        viewModel.addIngredient(1L, "Harina", "500", "g")

        val ingredients = viewModel.uiState.value.ingredients
        assertEquals(1, ingredients.size)
        assertEquals("Harina", ingredients[0].name)
        assertEquals("500", ingredients[0].quantity)
        assertEquals("g", ingredients[0].unit)
    }

    @Test
    fun saveRecipe_variantMode_savesWithOriginalRecipeId() = runBlocking {
        val fakeRepo = FakeRecipeRepository()
        val fakeIngRepo = FakeIngredientRepository()
        val fakeCatRepo = FakeCategoryRepository()

        val viewModel = RecipeFormViewModel(fakeRepo, fakeIngRepo, fakeCatRepo, Dispatchers.Unconfined, Dispatchers.Unconfined)
        viewModel.initForm(RecipeFormMode.Variant(10L))
        delay(50)

        viewModel.updateName("Receta Variante")
        viewModel.toggleCategory("cena")
        viewModel.updateDifficulty("facil")
        viewModel.updatePrepTime("30")
        viewModel.addIngredient(1L, "Tomate", "2", "unidades")
        viewModel.addStep("Picar el tomate")

        var savedCalled = false
        viewModel.saveRecipe {
            savedCalled = true
        }
        delay(50)

        assertTrue(savedCalled)
        assertEquals("Receta Variante", fakeRepo.createdRecipe?.name)
        assertEquals("almuerzo,cena", fakeRepo.createdRecipe?.category)
        assertEquals(10L, fakeRepo.createdRecipe?.originalRecipeId)
    }
}
