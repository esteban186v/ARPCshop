package com.arpc.shop.features.recetario.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientCategory
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.IngredientCategoryRepository
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.withContext

sealed class RecipeFormMode {
    data object Create : RecipeFormMode()
    data class Edit(val recipeId: Long) : RecipeFormMode()
    data class Variant(val originalRecipeId: Long) : RecipeFormMode()
}

data class SelectedIngredientItem(
    val ingredientId: Long,
    val name: String,
    val quantity: String,
    val unit: String
)

data class RecipeFormUIState(
    val mode: RecipeFormMode = RecipeFormMode.Create,
    val name: String = "",
    val categories: Set<String> = setOf("almuerzo"),
    val difficulty: String = "facil",
    val prepTimeMinutes: String = "30",
    val originalRecipeId: Long? = null,
    val ingredients: List<SelectedIngredientItem> = emptyList(),
    val steps: List<String> = emptyList(),
    val validationErrors: List<String> = emptyList(),
    val isSaved: Boolean = false,
    val isSaving: Boolean = false
)

class RecipeFormViewModel(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val categoryRepository: IngredientCategoryRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeFormUIState())
    val uiState: StateFlow<RecipeFormUIState> = _uiState.asStateFlow()

    val allRecipes: StateFlow<List<Recipe>> = recipeRepository.getAllRecipes()
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val availableIngredients: StateFlow<List<Ingredient>> = ingredientRepository.getAllIngredients()
        .let { flow ->
            val stateFlow = MutableStateFlow<List<Ingredient>>(emptyList())
            viewModelScope.launch(dispatcher) {
                flow.collect { stateFlow.value = it }
            }
            stateFlow.asStateFlow()
        }

    val availableCategories: StateFlow<List<IngredientCategory>> = categoryRepository.getAllCategories()
        .let { flow ->
            val stateFlow = MutableStateFlow<List<IngredientCategory>>(emptyList())
            viewModelScope.launch(dispatcher) {
                flow.collect { stateFlow.value = it }
            }
            stateFlow.asStateFlow()
        }

    private var initializedMode: RecipeFormMode? = null

    fun initForm(mode: RecipeFormMode) {
        if (initializedMode == mode) return
        initializedMode = mode
        _uiState.value = RecipeFormUIState(mode = mode)

        viewModelScope.launch(dispatcher) {
            when (mode) {
                is RecipeFormMode.Create -> {
                    // Defaults
                }
                is RecipeFormMode.Edit -> {
                    val full = recipeRepository.getRecipeFull(mode.recipeId)
                    if (full != null) {
                        _uiState.value = _uiState.value.copy(
                            name = full.recipe.name,
                            categories = full.recipe.category.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet(),
                            difficulty = full.recipe.difficulty,
                            prepTimeMinutes = full.recipe.prepTimeMinutes.toString(),
                            originalRecipeId = full.recipe.originalRecipeId,
                            ingredients = full.ingredients.map { item ->
                                SelectedIngredientItem(
                                    ingredientId = item.ingredient.id,
                                    name = item.ingredient.name,
                                    quantity = item.recipeIngredient.quantity,
                                    unit = item.recipeIngredient.unit
                                )
                            },
                            steps = full.steps.map { it.text }
                        )
                    }
                }
                is RecipeFormMode.Variant -> {
                    val full = recipeRepository.getRecipeFull(mode.originalRecipeId)
                    _uiState.value = _uiState.value.copy(
                        name = if (full != null) "${full.recipe.name} (variante)" else _uiState.value.name,
                        categories = full?.recipe?.category?.split(',')?.map { it.trim().lowercase() }?.filter { it.isNotEmpty() }?.toSet()
                            ?: _uiState.value.categories,
                        difficulty = full?.recipe?.difficulty ?: _uiState.value.difficulty,
                        prepTimeMinutes = full?.recipe?.prepTimeMinutes?.toString() ?: _uiState.value.prepTimeMinutes,
                        originalRecipeId = mode.originalRecipeId,
                        ingredients = full?.ingredients?.map { item ->
                            SelectedIngredientItem(
                                ingredientId = item.ingredient.id,
                                name = item.ingredient.name,
                                quantity = item.recipeIngredient.quantity,
                                unit = item.recipeIngredient.unit
                            )
                        } ?: _uiState.value.ingredients,
                        steps = full?.steps?.map { it.text } ?: _uiState.value.steps
                    )
                }
            }
        }
    }

    fun selectBaseRecipeForVariant(originalRecipeId: Long) {
        initializedMode = null
        initForm(RecipeFormMode.Variant(originalRecipeId))
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name, validationErrors = emptyList())
    }

    fun toggleCategory(category: String) {
        val selected = _uiState.value.categories.toMutableSet()
        if (!selected.add(category.lowercase())) selected.remove(category.lowercase())
        _uiState.value = _uiState.value.copy(categories = selected, validationErrors = emptyList())
    }

    fun updateDifficulty(difficulty: String) {
        _uiState.value = _uiState.value.copy(difficulty = difficulty, validationErrors = emptyList())
    }

    fun updatePrepTime(time: String) {
        _uiState.value = _uiState.value.copy(prepTimeMinutes = time, validationErrors = emptyList())
    }

    fun addIngredient(ingredientId: Long, name: String, quantity: String, unit: String) {
        val current = _uiState.value.ingredients.toMutableList()
        current.add(
            SelectedIngredientItem(
                ingredientId = ingredientId,
                name = name,
                quantity = quantity,
                unit = unit
            )
        )
        _uiState.value = _uiState.value.copy(ingredients = current, validationErrors = emptyList())
    }

    fun removeIngredient(index: Int) {
        val current = _uiState.value.ingredients.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _uiState.value = _uiState.value.copy(ingredients = current)
        }
    }

    fun addStep(text: String) {
        if (text.isNotBlank()) {
            val current = _uiState.value.steps.toMutableList()
            current.add(text.trim())
            _uiState.value = _uiState.value.copy(steps = current, validationErrors = emptyList())
        }
    }

    fun updateStep(index: Int, text: String) {
        val current = _uiState.value.steps.toMutableList()
        if (index in current.indices) {
            current[index] = text
            _uiState.value = _uiState.value.copy(steps = current)
        }
    }

    fun removeStep(index: Int) {
        val current = _uiState.value.steps.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _uiState.value = _uiState.value.copy(steps = current)
        }
    }

    fun validateForm(): List<String> {
        val errors = mutableListOf<String>()
        val state = _uiState.value

        if (state.name.isBlank()) {
            errors.add("El nombre de la receta es obligatorio.")
        }
        if (state.categories.isEmpty()) {
            errors.add("La categoría es obligatoria.")
        }
        if (state.difficulty.isBlank()) {
            errors.add("La dificultad es obligatoria.")
        }
        val timeInt = state.prepTimeMinutes.toIntOrNull()
        if (timeInt == null || timeInt <= 0) {
            errors.add("El tiempo debe ser un número entero positivo.")
        }
        if (state.ingredients.isEmpty()) {
            errors.add("Debes seleccionar al menos 1 ingrediente.")
        }
        if (state.steps.isEmpty() || state.steps.all { it.isBlank() }) {
            errors.add("Debes agregar al menos 1 paso de preparación.")
        }

        return errors
    }

    fun saveRecipe(onSaved: () -> Unit) {
        if (_uiState.value.isSaving) return
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(validationErrors = errors)
            return
        }

        val state = _uiState.value
        val prepTime = state.prepTimeMinutes.toInt()
        _uiState.value = state.copy(isSaving = true, validationErrors = emptyList())

        viewModelScope.launch(dispatcher) {
            try {
                val recipeIdToUse = when (val m = state.mode) {
                    is RecipeFormMode.Edit -> m.recipeId
                    else -> 0L
                }

                val recipe = Recipe(
                    id = recipeIdToUse,
                    name = state.name.trim(),
                    category = state.categories.sorted().joinToString(",") { it.lowercase().trim() },
                    difficulty = state.difficulty.lowercase().trim(),
                    prepTimeMinutes = prepTime,
                    originalRecipeId = state.originalRecipeId
                )

                val ingredientsList = state.ingredients.map {
                    Pair(it.ingredientId, Pair(it.quantity, it.unit))
                }
                val stepsList = state.steps.filter { it.isNotBlank() }

                // Fija la unidad canónica (g, ml o unidad) del ingrediente según la unidad usada.
                state.ingredients.forEach { item ->
                    ingredientRepository.ensureCanonicalUnit(item.ingredientId, item.unit)
                }

                if (state.mode is RecipeFormMode.Edit) {
                    recipeRepository.updateRecipe(recipe, ingredientsList, stepsList)
                } else {
                    recipeRepository.createRecipe(recipe, ingredientsList, stepsList)
                }

                withContext(mainDispatcher) {
                    _uiState.value = _uiState.value.copy(isSaved = true, isSaving = false)
                    onSaved()
                }
            } catch (error: Exception) {
                withContext(mainDispatcher) {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        validationErrors = listOf("No se pudo guardar la receta. Inténtalo nuevamente.")
                    )
                }
            }
        }
    }

    fun createInlineIngredient(name: String, categoryId: Long?, onCreated: (Long, String) -> Unit) {
        viewModelScope.launch(dispatcher) {
            val newId = ingredientRepository.createIngredient(name.trim(), categoryId)
            onCreated(newId, name.trim())
        }
    }

    fun createInlineCategory(name: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch(dispatcher) {
            val newId = categoryRepository.createCategory(name.trim())
            onCreated(newId)
        }
    }
}
