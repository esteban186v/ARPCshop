package com.arpc.shop.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus

class HomeViewModel(
    recipeRepository: RecipeRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default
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
}
