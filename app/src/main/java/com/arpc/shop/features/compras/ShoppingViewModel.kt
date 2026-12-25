package com.arpc.shop.features.compras

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.PriceObservationEntity
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import com.arpc.shop.core.repository.ShoppingRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShoppingUiState(
    val items: List<ShoppingItemEntity> = emptyList(),
    val stores: List<StoreEntity> = emptyList(),
    val prices: List<PriceObservationEntity> = emptyList(),
    val periodName: String = "Programado para el mes siguiente",
    val isLoading: Boolean = false
)

class ShoppingViewModel(
    private val menuRepository: MenuRepository,
    private val recipeRepository: RecipeRepository,
    private val shoppingRepository: ShoppingRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShoppingUiState())
    val uiState: StateFlow<ShoppingUiState> = _uiState.asStateFlow()

    init {
        observeShoppingItems()
        observeStoresAndPrices()
        loadMonthlyShoppingList()
    }

    private fun observeShoppingItems() {
        viewModelScope.launch(dispatcher) {
            shoppingRepository.getShoppingItems().collect { dbItems ->
                _uiState.update { it.copy(items = dbItems) }
            }
        }
    }

    private fun observeStoresAndPrices() {
        viewModelScope.launch(dispatcher) {
            shoppingRepository.getStores().collect { storesList ->
                _uiState.update { it.copy(stores = storesList) }
            }
        }
        viewModelScope.launch(dispatcher) {
            shoppingRepository.getPriceObservations().collect { pricesList ->
                _uiState.update { it.copy(prices = pricesList) }
            }
        }
    }

    fun loadMonthlyShoppingList() {
        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val today = java.time.LocalDate.now()
                val first = today.plusMonths(1).withDayOfMonth(1)
                val last = first.plusMonths(1).minusDays(1)
                val zone = java.time.ZoneId.systemDefault()
                val start = first.atStartOfDay(zone).toInstant().toEpochMilli()
                val end = last.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
                val existing = shoppingRepository.getShoppingItems().first()
                    .associateBy { it.id }
                val conversions = shoppingRepository.getConversions().first()
                val stockList = shoppingRepository.getStockItems().first()
                val stockByIngredientId = stockList.filter { it.ingredientId != null }.associateBy { it.ingredientId!! }
                val stockByName = stockList.associateBy { it.ingredientName.lowercase().trim() }

                val menus = menuRepository.obtenerTodosLosMenus().first()
                    .filter { !it.isTemplate && it.endDate >= start && it.startDate <= end }
                val menuDays = menus.flatMap { menu ->
                    menuRepository.obtenerMenuConDias(menu.id).first()?.days.orEmpty()
                }
                val ingredientAmounts = mutableListOf<ShoppingIngredientAmount>()
                menuDays.filter { it.day.date in start..end }.forEach { day ->
                    day.meals.forEach { meal ->
                        meal.recipe?.let { recipe ->
                            val full = recipeRepository.getRecipeFull(recipe.id) ?: return@let
                            full.ingredients.forEach { ingredient ->
                                ingredientAmounts += ShoppingIngredientAmount(
                                    name = ingredient.ingredient.name,
                                    quantity = ingredient.recipeIngredient.quantity,
                                    unit = ingredient.recipeIngredient.unit,
                                    ingredientId = ingredient.ingredient.id,
                                    canonicalUnit = ingredient.ingredient.canonicalUnit
                                )
                            }
                        }
                    }
                }
                val generated = aggregateShoppingIngredients(ingredientAmounts, conversions).map { ingredient ->
                    val normalizedName = ingredient.name.lowercase().trim()
                    val normalizedUnit = ingredient.unit.lowercase().trim()
                    val id = "generated:${ingredient.ingredientId ?: normalizedName}:$normalizedUnit"

                    val stockEntity = if (ingredient.ingredientId != null) {
                        stockByIngredientId[ingredient.ingredientId]
                    } else {
                        stockByName[normalizedName]
                    }

                    val currentStock = stockEntity?.currentStock ?: 0.0
                    val minThreshold = stockEntity?.minThreshold ?: 0.0
                    val needed = ingredient.quantity

                    val toBuy = if (ingredient.isConflict) {
                        0.0
                    } else {
                        computeToBuy(needed = needed, current = currentStock, min = minThreshold)
                    }

                    ShoppingItemEntity(
                        id = id,
                        ingredientName = ingredient.name.replaceFirstChar { it.uppercase() },
                        quantity = ingredient.quantity.toString(),
                        unit = ingredient.unit,
                        isPurchased = existing[id]?.isPurchased ?: false,
                        periodName = first.month.name.lowercase().replaceFirstChar { it.uppercase() } + " " + first.year,
                        ingredientId = ingredient.ingredientId,
                        quantityValue = needed,
                        stockAtGeneration = currentStock,
                        minAtGeneration = minThreshold,
                        toBuyQuantity = toBuy
                    )
                }
                shoppingRepository.replaceGeneratedShoppingItems(generated)
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun togglePurchased(itemId: String) {
        val currentItem = _uiState.value.items.firstOrNull { it.id == itemId } ?: return
        val newStatus = !currentItem.isPurchased
        viewModelScope.launch(dispatcher) {
            shoppingRepository.updatePurchasedStatus(itemId, newStatus)
        }
    }

    fun addStore(name: String, region: String, url: String) {
        if (name.isBlank() || region.isBlank() || !url.isValidWebUrl()) return
        viewModelScope.launch(dispatcher) {
            shoppingRepository.addStore(
                StoreEntity(
                    id = "store_${System.currentTimeMillis()}",
                    name = name.trim(),
                    region = region.trim(),
                    url = url.trim()
                )
            )
        }
    }

    fun addPriceObservation(
        ingredientName: String,
        storeName: String,
        productUrl: String,
        price: Double,
        currency: String = "EUR",
        isManual: Boolean = true
    ) {
        if (ingredientName.isBlank() || storeName.isBlank() || price <= 0.0) return
        viewModelScope.launch(dispatcher) {
            val cleanedName = ingredientName.trim().replace(Regex("\\s+"), " ")
            val normalizedName = _uiState.value.items.firstOrNull {
                it.ingredientName.trim().replace(Regex("\\s+"), " ").equals(cleanedName, ignoreCase = true)
            }?.ingredientName ?: cleanedName.replaceFirstChar { it.uppercase() }
            shoppingRepository.addPriceObservation(
                PriceObservationEntity(
                    id = "price_${System.currentTimeMillis()}",
                    ingredientName = normalizedName,
                    storeName = storeName.trim(),
                    productUrl = productUrl.trim().takeIf { it.isValidWebUrl() }.orEmpty(),
                    price = price,
                    currency = currency.trim(),
                    observedAt = System.currentTimeMillis(),
                    isManual = isManual
                )
            )
        }
    }
}

private fun String.isValidWebUrl(): Boolean = runCatching {
    val uri = java.net.URI(trim())
    uri.scheme in setOf("http", "https") && !uri.host.isNullOrBlank()
}.getOrDefault(false)
