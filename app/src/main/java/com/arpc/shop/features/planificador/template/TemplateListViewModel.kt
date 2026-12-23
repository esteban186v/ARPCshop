package com.arpc.shop.features.planificador.template

import kotlinx.coroutines.plus
import kotlinx.coroutines.flow.map
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.MenuTemplateRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TemplateListViewModel(
    menuTemplateRepository: MenuTemplateRepository,
    private val menuRepository: MenuRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    val templates: StateFlow<List<Menu>> = menuTemplateRepository.listarPlantillas()
        .map { menus -> menus.filter { it.isTemplate } }
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun mealCount(id: Long) = menuRepository.obtenerMenuConDias(id).map { menu ->
        menu?.days?.sumOf { day -> day.meals.count { it.recipe != null } } ?: 0
    }

    fun deleteTemplate(templateId: Long) {
        viewModelScope.launch(dispatcher) {
            menuRepository.eliminarMenu(templateId)
        }
    }
}
