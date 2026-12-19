package com.arpc.shop.features.home

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuMeal
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.Preparation
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeWithVariants
import com.arpc.shop.core.repository.MenuRepository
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

    private class FakeMenuRepository(
        private val preparationsList: List<MenuMealWithPreparation> = emptyList()
    ) : MenuRepository {
        var confirmedMealId: Long? = null
        var confirmedState: Boolean? = null

        override suspend fun crearMenu(name: String, startDate: Long, endDate: Long, selectedDaysOfWeek: List<Int>): Long = 1L
        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(null)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {
            confirmedMealId = menuMealId
            confirmedState = confirmed
        }
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> = MutableStateFlow(preparationsList)
        override suspend fun eliminarMenu(menuId: Long) {}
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
        val fakeMenuRepo = FakeMenuRepository()
        val viewModel = HomeViewModel(fakeRepo, fakeMenuRepo, Dispatchers.Unconfined)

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
        val fakeMenuRepo = FakeMenuRepository()
        val viewModel = HomeViewModel(fakeRepo, fakeMenuRepo, Dispatchers.Unconfined)

        delay(50)

        val recent = viewModel.recentRecipes.value
        assertEquals(0, recent.size)
    }

    @Test
    fun todayPreparations_exposesMealsForToday() = runBlocking {
        val preps = listOf(
            MenuMealWithPreparation(
                meal = MenuMeal(id = 1L, menuDayId = 10L, mealType = "almuerzo", recipeId = 100L),
                preparation = Preparation(id = 1L, menuMealId = 1L, confirmed = true),
                recipe = Recipe(id = 100L, name = "Milanesa", category = "almuerzo", difficulty = "facil", prepTimeMinutes = 30)
            )
        )
        val fakeRecipeRepo = FakeRecipeRepository(emptyList())
        val fakeMenuRepo = FakeMenuRepository(preps)
        val viewModel = HomeViewModel(fakeRecipeRepo, fakeMenuRepo, Dispatchers.Unconfined)

        delay(50)

        val todayPreps = viewModel.todayPreparations.value
        assertEquals(1, todayPreps.size)
        assertEquals(1L, todayPreps[0].meal.id)
        assertEquals("almuerzo", todayPreps[0].meal.mealType)
        assertEquals(true, todayPreps[0].preparation?.confirmed)
    }

    @Test
    fun todayPreparations_respectsFixedMealOrder() = runBlocking {
        val preps = listOf(
            MenuMealWithPreparation(meal = MenuMeal(id = 1L, menuDayId = 10L, mealType = "cena", recipeId = 1L)),
            MenuMealWithPreparation(meal = MenuMeal(id = 2L, menuDayId = 10L, mealType = "desayuno", recipeId = 2L)),
            MenuMealWithPreparation(meal = MenuMeal(id = 3L, menuDayId = 10L, mealType = "almuerzo", recipeId = 3L))
        )
        val fakeRecipeRepo = FakeRecipeRepository(emptyList())
        val fakeMenuRepo = FakeMenuRepository(preps)
        val viewModel = HomeViewModel(fakeRecipeRepo, fakeMenuRepo, Dispatchers.Unconfined)

        delay(50)

        val todayPreps = viewModel.todayPreparations.value
        assertEquals(3, todayPreps.size)
        assertEquals("desayuno", todayPreps[0].meal.mealType)
        assertEquals("almuerzo", todayPreps[1].meal.mealType)
        assertEquals("cena", todayPreps[2].meal.mealType)
    }

    @Test
    fun togglePreparation_invokesRepository() = runBlocking {
        val fakeRecipeRepo = FakeRecipeRepository(emptyList())
        val fakeMenuRepo = FakeMenuRepository()
        val viewModel = HomeViewModel(fakeRecipeRepo, fakeMenuRepo, Dispatchers.Unconfined)

        viewModel.togglePreparation(50L, true)
        delay(50)

        assertEquals(50L, fakeMenuRepo.confirmedMealId)
        assertEquals(true, fakeMenuRepo.confirmedState)
    }

    @Test
    fun todayPreparations_emptyWhenNoMenuCoversToday() = runBlocking {
        val fakeRecipeRepo = FakeRecipeRepository(emptyList())
        val fakeMenuRepo = FakeMenuRepository(emptyList())
        val viewModel = HomeViewModel(fakeRecipeRepo, fakeMenuRepo, Dispatchers.Unconfined)

        delay(50)

        val todayPreps = viewModel.todayPreparations.value
        assertEquals(0, todayPreps.size)
    }
}
