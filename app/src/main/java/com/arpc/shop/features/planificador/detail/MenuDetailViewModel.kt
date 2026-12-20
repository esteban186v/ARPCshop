package com.arpc.shop.features.planificador.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.Preparation
import com.arpc.shop.core.database.PreparationDao
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.runBlocking

data class MenuDetailUiState(
    val menu: Menu? = null,
    val days: List<MenuDayWithMeals> = emptyList(),
    val preparations: Map<Long, Preparation> = emptyMap(),
    val daysWithoutRecipes: Int = 0,
    val isLoading: Boolean = true
)

val FIXED_MEAL_ORDER = listOf("desayuno", "almuerzo", "merienda", "cena", "postre", "bebida")

class MenuDetailViewModel(
    private val menuId: Long,
    private val menuRepository: MenuRepository,
    private val recipeRepository: RecipeRepository,
    private val preparationDao: PreparationDao,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val templates: com.arpc.shop.core.repository.MenuTemplateRepository? = null
) : ViewModel() {

    val allRecipes: StateFlow<List<Recipe>> = recipeRepository.getAllRecipes()
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val uiState: StateFlow<MenuDetailUiState> = menuRepository.obtenerMenuConDias(menuId)
        .map { menuWithDays ->
            val menu = menuWithDays?.menu
            val rawDays = menuWithDays?.days?.sortedBy { it.day.date } ?: emptyList()
            
            // Sort meals in each day by FIXED_MEAL_ORDER
            val days = rawDays.map { dayWithMeals ->
                val sortedMeals = dayWithMeals.meals.sortedBy { mealWithRecipe ->
                    FIXED_MEAL_ORDER.indexOf(mealWithRecipe.meal.mealType.lowercase()).let { if (it >= 0) it else 99 }
                }
                dayWithMeals.copy(meals = sortedMeals)
            }

            // Fetch preparations for all meals
            val prepMap = mutableMapOf<Long, Preparation>()
            days.forEach { day ->
                day.meals.forEach { mealWithRecipe ->
                    val mealId = mealWithRecipe.meal.id
                    val prep = runBlocking { preparationDao.getByMenuMealId(mealId) }
                    if (prep != null) {
                        prepMap[mealId] = prep
                    }
                }
            }

            val daysWithoutRecipes = days.count { day ->
                day.meals.none { it.recipe != null && it.meal.recipeId != null }
            }

            MenuDetailUiState(
                menu = menu,
                days = days,
                preparations = prepMap,
                daysWithoutRecipes = daysWithoutRecipes,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = MenuDetailUiState()
        )

    suspend fun saveAsTemplate(name: String): Long =
        requireNotNull(templates).guardarComoPlantilla(menuId, name.trim())

    fun assignRecipe(menuMealId: Long, recipeId: Long) {
        viewModelScope.launch(dispatcher) {
            menuRepository.asignarRecetaAComida(menuMealId, recipeId)
        }
    }

    fun clearRecipe(menuMealId: Long) {
        viewModelScope.launch(dispatcher) {
            menuRepository.asignarRecetaAComida(menuMealId, null)
        }
    }

    fun confirmPreparation(menuMealId: Long, confirmed: Boolean) {
        viewModelScope.launch(dispatcher) {
            menuRepository.confirmarPreparacion(menuMealId, confirmed)
        }
    }
}
