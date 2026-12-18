package com.arpc.shop.features.recetario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    private val recipeRepository: RecipeRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _recipeFull = MutableStateFlow<RecipeFull?>(null)
    val recipeFull: StateFlow<RecipeFull?> = _recipeFull.asStateFlow()

    private val _parentRecipe = MutableStateFlow<Recipe?>(null)
    val parentRecipe: StateFlow<Recipe?> = _parentRecipe.asStateFlow()

    fun loadRecipe(recipeId: Long) {
        viewModelScope.launch(dispatcher) {
            val full = recipeRepository.getRecipeFull(recipeId)
            _recipeFull.value = full

            val originalId = full?.recipe?.originalRecipeId
            if (originalId != null) {
                _parentRecipe.value = recipeRepository.getRecipeById(originalId)
            } else {
                _parentRecipe.value = null
            }
        }
    }

    fun deleteRecipe(onDeleted: () -> Unit) {
        val currentId = _recipeFull.value?.recipe?.id ?: return
        viewModelScope.launch(dispatcher) {
            recipeRepository.deleteRecipe(currentId)
            onDeleted()
        }
    }
}
