package com.arpc.shop.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.StockItemEntity
import com.arpc.shop.core.repository.ShoppingRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus

/** Ingrediente cuyo stock está por debajo de un mínimo configurado por el usuario. */
data class LowStockAlert(
    val stockId: String,
    val name: String,
    val currentStock: Double,
    val unit: String,
    val minThreshold: Double
)

data class HomeStockUiState(
    val totalItems: Int = 0,
    val alerts: List<LowStockAlert> = emptyList(),
    val withoutMinimum: Int = 0
)

/**
 * Regla de negocio del indicador de stock:
 * un ingrediente solo se marca como "stock bajo" cuando el usuario configuró un mínimo
 * (minThreshold > 0) y la cantidad actual está por debajo de ese mínimo.
 * Sin mínimo configurado no se genera ninguna alerta.
 */
internal fun buildHomeStockState(items: List<StockItemEntity>): HomeStockUiState {
    val alerts = items
        .filter { it.minThreshold > 0.0 && it.currentStock < it.minThreshold }
        .sortedBy { it.ingredientName.lowercase() }
        .map { item ->
            LowStockAlert(
                stockId = item.id,
                name = item.ingredientName,
                currentStock = item.currentStock,
                unit = item.unit,
                minThreshold = item.minThreshold
            )
        }
    return HomeStockUiState(
        totalItems = items.size,
        alerts = alerts,
        withoutMinimum = items.count { it.minThreshold <= 0.0 }
    )
}

class HomeStockViewModel(
    shoppingRepository: ShoppingRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    val uiState: StateFlow<HomeStockUiState> = shoppingRepository.getStockItems()
        .map { items -> buildHomeStockState(items) }
        .stateIn(
            scope = viewModelScope + dispatcher,
            started = SharingStarted.Eagerly,
            initialValue = HomeStockUiState()
        )
}
