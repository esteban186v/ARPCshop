package com.arpc.shop.features.planificador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.repository.MenuRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MenuFormState(
    val name: String = "",
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis() + 6L * 24 * 60 * 60 * 1000, // 7 days later
    val selectedDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Lunes...7=Domingo
    val errors: List<String> = emptyList()
)

class MenuFormViewModel(
    private val menuRepository: MenuRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuFormState())
    val uiState: StateFlow<MenuFormState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, errors = emptyList()) }
    }

    fun updateStartDate(date: Long) {
        _uiState.update { it.copy(startDate = date, errors = emptyList()) }
    }

    fun updateEndDate(date: Long) {
        _uiState.update { it.copy(endDate = date, errors = emptyList()) }
    }

    fun toggleDay(day: Int) {
        _uiState.update { state ->
            val newDays = if (state.selectedDays.contains(day)) {
                state.selectedDays - day
            } else {
                state.selectedDays + day
            }
            state.copy(selectedDays = newDays, errors = emptyList())
        }
    }

    fun saveMenu(onSaved: () -> Unit) {
        val state = _uiState.value
        val errors = mutableListOf<String>()

        if (state.name.isBlank()) {
            errors.add("El nombre del menú es obligatorio.")
        }
        if (state.endDate < state.startDate) {
            errors.add("La fecha de fin no puede ser anterior a la fecha de inicio.")
        }
        if (state.selectedDays.isEmpty()) {
            errors.add("Debes seleccionar al menos un día de la semana.")
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        viewModelScope.launch(dispatcher) {
            try {
                menuRepository.crearMenu(
                    name = state.name.trim(),
                    startDate = state.startDate,
                    endDate = state.endDate,
                    selectedDaysOfWeek = state.selectedDays.sorted()
                )
                onSaved()
            } catch (e: Exception) {
                _uiState.update { it.copy(errors = listOf(e.message ?: "Error al guardar el menú")) }
            }
        }
    }
}
