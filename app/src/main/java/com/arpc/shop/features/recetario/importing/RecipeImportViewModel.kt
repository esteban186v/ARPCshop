package com.arpc.shop.features.recetario.importing

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ImportUIState {
    data object Idle : ImportUIState()
    data object Parsing : ImportUIState()
    data class Success(val recipeId: Long, val recipeDto: RecipeDTO) : ImportUIState()
    data class Error(val message: String) : ImportUIState()
}

class RecipeImportViewModel(
    private val parserService: RecipeParserService,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow<ImportUIState>(ImportUIState.Idle)
    val uiState: StateFlow<ImportUIState> = _uiState.asStateFlow()

    fun importFile(context: Context, uri: Uri, fileName: String) {
        _uiState.value = ImportUIState.Parsing
        viewModelScope.launch(dispatcher) {
            val result = parserService.importAndSave(context, uri, fileName)
            result.fold(
                onSuccess = { (recipeId, dto) ->
                    _uiState.value = ImportUIState.Success(recipeId, dto)
                },
                onFailure = { error ->
                    _uiState.value = ImportUIState.Error(error.message ?: "Error al importar la receta.")
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = ImportUIState.Idle
    }
}
