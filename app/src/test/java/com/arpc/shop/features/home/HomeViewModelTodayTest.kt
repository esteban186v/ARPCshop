package com.arpc.shop.features.home

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class HomeViewModelTodayTest {

    private class FakeRecipeRepository : RecipeRepository {
        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 1L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {}
        override suspend fun getRecipeById(id: Long): Recipe? = null
        override suspend fun getRecipeFull(id: Long): com.arpc.shop.core.database.RecipeFull? = null
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(emptyList())
        override fun getRecipesWithVariants(): Flow<List<com.arpc.shop.core.database.RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    private class FakeMenuRepository : MenuRepository {
        val queriedTimestamps = mutableListOf<Long>()

        override suspend fun crearMenu(name: String, startDate: Long, endDate: Long, selectedDaysOfWeek: List<Int>): Long = 1L
        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(null)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {}
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> {
            queriedTimestamps.add(today)
            return MutableStateFlow(emptyList())
        }
        override suspend fun eliminarMenu(menuId: Long) {}
    }

    private fun startOfDay(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun refreshToday_updatesTodayTimestampWhenClockChangesToDay2() = runBlocking {
        var currentTime = startOfDay(2026, Calendar.DECEMBER, 27) + 10 * 3600 * 1000L // Day 1 10:00 AM
        val fakeClock = { currentTime }

        val menuRepo = FakeMenuRepository()
        val recipeRepo = FakeRecipeRepository()

        val viewModel = HomeViewModel(
            recipeRepository = recipeRepo,
            menuRepository = menuRepo,
            dispatcher = Dispatchers.Unconfined,
            now = fakeClock
        )

        val day1Start = startOfDay(2026, Calendar.DECEMBER, 27)
        assertEquals(day1Start, menuRepo.queriedTimestamps.last())

        // Simulate midnight transition to Day 2
        currentTime = startOfDay(2026, Calendar.DECEMBER, 28) + 8 * 3600 * 1000L // Day 2 08:00 AM

        // Call refreshToday()
        viewModel.refreshToday()

        val day2Start = startOfDay(2026, Calendar.DECEMBER, 28)
        assertEquals(day2Start, menuRepo.queriedTimestamps.last())
    }

    @Test
    fun withoutRefreshToday_flowStaysOnDay1TimestampEvenIfClockAdvanced() = runBlocking {
        var currentTime = startOfDay(2026, Calendar.DECEMBER, 27) + 10 * 3600 * 1000L // Day 1
        val fakeClock = { currentTime }

        val menuRepo = FakeMenuRepository()
        val recipeRepo = FakeRecipeRepository()

        val viewModel = HomeViewModel(
            recipeRepository = recipeRepo,
            menuRepository = menuRepo,
            dispatcher = Dispatchers.Unconfined,
            now = fakeClock
        )

        val day1Start = startOfDay(2026, Calendar.DECEMBER, 27)
        val initialQueriesCount = menuRepo.queriedTimestamps.size
        assertEquals(day1Start, menuRepo.queriedTimestamps.last())

        // Simulate advancing clock to Day 2 WITHOUT calling refreshToday()
        currentTime = startOfDay(2026, Calendar.DECEMBER, 28) + 8 * 3600 * 1000L

        // Flow query timestamp remains day 1
        assertEquals(day1Start, menuRepo.queriedTimestamps.last())
    }
}
