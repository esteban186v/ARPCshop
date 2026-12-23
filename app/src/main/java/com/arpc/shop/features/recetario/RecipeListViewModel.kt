package com.arpc.shop.features.recetario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.RecipeWithVariants
import com.arpc.shop.core.database.categorySet
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeListViewModel(
    private val recipeRepository: RecipeRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    val recipesWithVariants: StateFlow<List<RecipeWithVariants>> = combine(
        recipeRepository.getRecipesWithVariants(),
        _selectedCategory
    ) { list, category ->
        if (category == null) {
            list
        } else {
            list.filter { recipeWithVariants ->
                category.lowercase() in recipeWithVariants.recipe.categorySet()
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setCategoryFilter(category: String?) {
        _selectedCategory.value = category
    }

    fun deleteRecipe(recipeId: Long) {
        viewModelScope.launch(dispatcher) {
            recipeRepository.deleteRecipe(recipeId)
        }
    }
}
