package com.arpc.shop.features.planificador

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.repository.MenuRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MenuListViewModel(
    private val menuRepository: MenuRepository
) : ViewModel() {

    val menus: StateFlow<List<Menu>> = menuRepository.obtenerTodosLosMenus()
        .map { list ->
            list.filter { !it.isTemplate }.sortedByDescending { it.startDate }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun deleteMenu(menuId: Long) {
        viewModelScope.launch {
            menuRepository.eliminarMenu(menuId)
        }
    }
}
