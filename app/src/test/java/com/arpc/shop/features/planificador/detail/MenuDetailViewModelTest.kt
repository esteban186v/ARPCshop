package com.arpc.shop.features.planificador.detail

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.MenuMeal
import com.arpc.shop.core.database.MenuMealWithRecipe
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.Preparation
import com.arpc.shop.core.database.PreparationDao
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuDetailViewModelTest {

    private class FakeMenuRepository(
        private val menuWithDays: MenuWithDays?
    ) : MenuRepository {
        var assignedMealId: Long? = null
        var assignedRecipeId: Long? = null
        var confirmedMealId: Long? = null
        var confirmedFlag: Boolean? = null

        override suspend fun crearMenu(name: String, startDate: Long, endDate: Long, selectedDaysOfWeek: List<Int>): Long = 1L
        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(menuWithDays)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {
            assignedMealId = menuMealId
            assignedRecipeId = recipeId
        }
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {
            confirmedMealId = menuMealId
            confirmedFlag = confirmed
        }
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<com.arpc.shop.core.database.MenuMealWithPreparation>> = MutableStateFlow(emptyList())
        override suspend fun eliminarMenu(menuId: Long) {}
    }

    private class FakePreparationDao : PreparationDao {
        override fun observeMenu(menuId: Long) = kotlinx.coroutines.flow.flowOf(emptyList<Preparation>())
        var preparation: Preparation? = null
        override suspend fun insert(preparation: Preparation): Long = 1L
        override suspend fun update(preparation: Preparation) {}
        override suspend fun getByMenuMealId(menuMealId: Long): Preparation? = preparation
        override suspend fun deleteByMenuMealId(menuMealId: Long) {}
    }

    private class FakeRecipeRepository(
        private val recipesList: List<Recipe> = emptyList()
    ) : RecipeRepository {
        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 1L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {}
        override suspend fun getRecipeById(id: Long): Recipe? = null
        override suspend fun getRecipeFull(id: Long): com.arpc.shop.core.database.RecipeFull? = null
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(recipesList)
        override fun getRecipesWithVariants(): Flow<List<com.arpc.shop.core.database.RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    @Test
    fun assignRecipe_callsRepository() = runBlocking {
        val menu = Menu(id = 1L, name = "Test Menu", startDate = 0L, endDate = 0L)
        val day = MenuDay(id = 10L, menuId = 1L, date = 0L, dayOfWeek = 1)
        val meal = MenuMeal(id = 100L, menuDayId = 10L, mealType = "almuerzo", recipeId = null)
        val menuWithDays = MenuWithDays(menu = menu, days = listOf(MenuDayWithMeals(day = day, meals = listOf(MenuMealWithRecipe(meal = meal, recipe = null)))))

        val menuRepo = FakeMenuRepository(menuWithDays)
        val recipeRepo = FakeRecipeRepository()
        val prepDao = FakePreparationDao()

        val viewModel = MenuDetailViewModel(1L, menuRepo, recipeRepo, prepDao, Dispatchers.Unconfined)

        viewModel.assignRecipe(100L, 5L)

        assertEquals(100L, menuRepo.assignedMealId)
        assertEquals(5L, menuRepo.assignedRecipeId)
    }

    @Test
    fun confirmPreparation_callsRepository() = runBlocking {
        val menu = Menu(id = 1L, name = "Test Menu", startDate = 0L, endDate = 0L)
        val day = MenuDay(id = 10L, menuId = 1L, date = 0L, dayOfWeek = 1)
        val meal = MenuMeal(id = 100L, menuDayId = 10L, mealType = "almuerzo", recipeId = 5L)
        val menuWithDays = MenuWithDays(menu = menu, days = listOf(MenuDayWithMeals(day = day, meals = listOf(MenuMealWithRecipe(meal = meal, recipe = Recipe(id = 5L, name = "Milanesa", category = "almuerzo", difficulty = "facil", prepTimeMinutes = 20))))))

        val menuRepo = FakeMenuRepository(menuWithDays)
        val recipeRepo = FakeRecipeRepository()
        val prepDao = FakePreparationDao()

        val viewModel = MenuDetailViewModel(1L, menuRepo, recipeRepo, prepDao, Dispatchers.Unconfined)

        viewModel.confirmPreparation(100L, true)

        assertEquals(100L, menuRepo.confirmedMealId)
        assertEquals(true, menuRepo.confirmedFlag)
    }

    @Test
    fun daysWithoutRecipes_countsCorrectly() = runBlocking {
        val menu = Menu(id = 1L, name = "Test Menu", startDate = 0L, endDate = 0L)
        val day1 = MenuDay(id = 10L, menuId = 1L, date = 0L, dayOfWeek = 1)
        val day2 = MenuDay(id = 11L, menuId = 1L, date = 1000L, dayOfWeek = 2)

        // Day 1: no recipes assigned
        val mealsDay1 = listOf(MenuMealWithRecipe(meal = MenuMeal(id = 101L, menuDayId = 10L, mealType = "almuerzo", recipeId = null), recipe = null))
        // Day 2: recipe assigned
        val recipe = Recipe(id = 5L, name = "Milanesa", category = "almuerzo", difficulty = "facil", prepTimeMinutes = 20)
        val mealsDay2 = listOf(MenuMealWithRecipe(meal = MenuMeal(id = 102L, menuDayId = 11L, mealType = "almuerzo", recipeId = 5L), recipe = recipe))

        val menuWithDays = MenuWithDays(
            menu = menu,
            days = listOf(
                MenuDayWithMeals(day = day1, meals = mealsDay1),
                MenuDayWithMeals(day = day2, meals = mealsDay2)
            )
        )

        val menuRepo = FakeMenuRepository(menuWithDays)
        val recipeRepo = FakeRecipeRepository()
        val prepDao = FakePreparationDao()

        val viewModel = MenuDetailViewModel(1L, menuRepo, recipeRepo, prepDao, Dispatchers.Unconfined)

        assertEquals(1, viewModel.uiState.value.daysWithoutRecipes)
    }
/**
    @Test
    fun recipesForCategory_returnsOnlyMatchingCategory() = runBlocking {
        val recipes = listOf(
            Recipe(id = 1L, name = "Tostadas", category = "desayuno", difficulty = "facil", prepTimeMinutes = 10),
            Recipe(id = 2L, name = "Lentejas", category = "almuerzo", difficulty = "medio", prepTimeMinutes = 40),
            Recipe(id = 3L, name = "Zumo", category = "bebida", difficulty = "facil", prepTimeMinutes = 5),
            Recipe(id = 4L, name = "Yogur", category = "desayuno", difficulty = "facil", prepTimeMinutes = 2)
        )

        val viewModel = MenuDetailViewModel(
            1L,
            FakeMenuRepository(null),
            FakeRecipeRepository(recipes),
            FakePreparationDao(),
            Dispatchers.Unconfined
        )

        val desayuno = viewModel.recipesForCategory("desayuno")

        assertEquals(listOf(1L, 4L), desayuno.map { it.id })
        assertTrue(desayuno.none { it.category != "desayuno" })
        assertEquals(1, viewModel.recipesForCategory("almuerzo").size)
        assertEquals(0, viewModel.recipesForCategory("postre").size)
    }**/
@Test
fun filterRecipesForMeal_returnsOnlyMatchingCategory() {
    val recipes = listOf(
        Recipe(id = 1L, name = "Tostadas", category = "desayuno", difficulty = "facil", prepTimeMinutes = 10),
        Recipe(id = 2L, name = "Lentejas", category = "almuerzo", difficulty = "medio", prepTimeMinutes = 40),
        Recipe(id = 3L, name = "Zumo", category = "bebida", difficulty = "facil", prepTimeMinutes = 5),
        Recipe(id = 4L, name = "Yogur", category = "desayuno", difficulty = "facil", prepTimeMinutes = 2)
    )

    val desayuno = filterRecipesForMeal(recipes, "desayuno")

    assertEquals(listOf(1L, 4L), desayuno.map { it.id })
    assertTrue(desayuno.none { it.category != "desayuno" })
    assertEquals(1, filterRecipesForMeal(recipes, "almuerzo").size)
    assertEquals(0, filterRecipesForMeal(recipes, "postre").size)
}

    @Test
    fun filterRecipesForMeal_appliesSearchWithinCategory() {
        val recipes = listOf(
            Recipe(id = 1L, name = "Tostadas", category = "desayuno", difficulty = "facil", prepTimeMinutes = 10),
            Recipe(id = 2L, name = "Lentejas", category = "almuerzo", difficulty = "medio", prepTimeMinutes = 40),
            Recipe(id = 4L, name = "Yogur", category = "desayuno", difficulty = "facil", prepTimeMinutes = 2)
        )

        val result = filterRecipesForMeal(recipes, "desayuno", "yog")

        assertEquals(listOf(4L), result.map { it.id })
    }
}
