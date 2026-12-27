package com.arpc.shop.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import java.util.Calendar

val FIXED_MEAL_ORDER = listOf("desayuno", "almuerzo", "merienda", "cena", "postre", "bebida")

class HomeViewModel(
    recipeRepository: RecipeRepository,
    private val menuRepository: MenuRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val now: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    val recentRecipes: StateFlow<List<Recipe>> = recipeRepository.getAllRecipes()
        .map { list ->
            list.sortedByDescending { it.updatedAt }.take(5)
        }
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val todayTimestamp = MutableStateFlow(getStartOfDayTimestamp(now()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val todayPreparations: StateFlow<List<MenuMealWithPreparation>> =
        todayTimestamp.flatMapLatest { timestamp ->
            menuRepository.obtenerPreparacionesDelDia(timestamp)
        }
        .map { list ->
            list.sortedBy { mealWithPrep ->
                FIXED_MEAL_ORDER.indexOf(mealWithPrep.meal.mealType.lowercase()).let { if (it >= 0) it else 99 }
            }
        }
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun refreshToday() {
        todayTimestamp.value = getStartOfDayTimestamp(now())
    }

    fun togglePreparation(menuMealId: Long, confirmed: Boolean) {
        viewModelScope.launch(dispatcher) {
            menuRepository.confirmarPreparacion(menuMealId, confirmed)
        }
    }

    private fun getStartOfDayTimestamp(timestamp: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}
