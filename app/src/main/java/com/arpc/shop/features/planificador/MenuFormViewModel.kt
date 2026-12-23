package com.arpc.shop.features.planificador

import kotlinx.coroutines.flow.first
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

internal fun calendarDay(base: Long, offset: Long = 0): Long {
    val zone = java.time.ZoneId.systemDefault()
    return java.time.Instant.ofEpochMilli(base).atZone(zone).toLocalDate()
        .plusDays(offset).atStartOfDay(zone).toInstant().toEpochMilli()
}

data class MenuFormState(
    val templateId: Long? = null,
    val source: String? = null,
    val legacyOrder: Boolean = false,
    val incomplete: Boolean = false,
    val saving: Boolean = false,
    val name: String = "",
    val startDate: Long = calendarDay(System.currentTimeMillis()),
    val endDate: Long = calendarDay(startDate, 6),
    val selectedDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Lunes...7=Domingo
    val errors: List<String> = emptyList()
)

class MenuFormViewModel(
    private val menuRepository: MenuRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val templates: com.arpc.shop.core.repository.MenuTemplateRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuFormState())
    val uiState: StateFlow<MenuFormState> = _uiState.asStateFlow()

    suspend fun openForm(id: Long?) {
        _uiState.value = MenuFormState(templateId = id)
        if (id == null) return
        val data = menuRepository.obtenerMenuConDias(id).first()
        if (data == null || !data.menu.isTemplate) {
            _uiState.update { it.copy(errors = listOf("La plantilla ya no está disponible.")) }
            return
        }
        val meals = data.days.flatMap { it.meals }
        _uiState.update { it.copy(
            source = data.menu.name,
            legacyOrder = data.days.any { it.day.date == 0L } &&
                data.days.distinctBy { it.day.dayOfWeek }.size < data.days.size,
            selectedDays = data.days.map { day -> day.day.dayOfWeek }.toSet().ifEmpty { it.selectedDays },
            incomplete = meals.isEmpty() || meals.any { meal -> meal.recipe == null }
        ) }
    }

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

        if (state.saving || (state.templateId != null && state.source == null)) return
        _uiState.update { it.copy(saving = true) }
        viewModelScope.launch(dispatcher) {
            try {
                if (state.templateId != null) {
                    val id = requireNotNull(templates).crearMenuDesdePlantilla(
                        state.templateId, state.startDate, state.endDate,
                        state.selectedDays.sorted(), state.name.trim()
                    )
                    check(id > 0) { "La plantilla ya no está disponible." }
                } else menuRepository.crearMenu(
                    name = state.name.trim(),
                    startDate = state.startDate,
                    endDate = state.endDate,
                    selectedDaysOfWeek = state.selectedDays.sorted()
                )
                onSaved()
            } catch (e: Exception) {
                _uiState.update { it.copy(saving = false, errors = listOf(e.message ?: "Error al guardar el menú")) }
            }
        }
    }
}
