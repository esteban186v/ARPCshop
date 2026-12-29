package com.arpc.shop.features.compras

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.PriceObservationEntity
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.price.PriceRefreshService
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import com.arpc.shop.core.repository.ShoppingRepository
import com.arpc.shop.core.units.Units
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ShoppingUiState(
    val items: List<ShoppingItemEntity> = emptyList(),
    val stores: List<StoreEntity> = emptyList(),
    val prices: List<PriceObservationEntity> = emptyList(),
    val storeUrls: List<IngredientStoreUrlEntity> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val conversions: List<UnitConversionEntity> = emptyList(),
    val storePlan: List<StorePlan> = emptyList(),
    val periodName: String = "Programado para el mes siguiente",
    val isLoading: Boolean = false,
    val isRefreshingPrices: Boolean = false,
    val priceMessage: String? = null
)

class ShoppingViewModel(
    private val menuRepository: MenuRepository,
    private val recipeRepository: RecipeRepository,
    private val shoppingRepository: ShoppingRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val ingredientRepository: IngredientRepository? = null,
    private val priceRefreshService: PriceRefreshService? = null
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
        viewModelScope.launch(dispatcher) {
            shoppingRepository.getAllStoreUrls().collect { urls ->
                _uiState.update { it.copy(storeUrls = urls, storePlan = buildStorePlan(it.items, urls, it.stores)) }
            }
        }
        viewModelScope.launch(dispatcher) {
            shoppingRepository.getConversions().collect { conversions ->
                _uiState.update { it.copy(conversions = conversions) }
            }
        }
        val repository = ingredientRepository
        if (repository != null) {
            viewModelScope.launch(dispatcher) {
                repository.getAllIngredients().collect { list ->
                    _uiState.update { it.copy(ingredients = list) }
                }
            }
        }
    }

    fun loadMonthlyShoppingList() {
        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val period = nextMonthPeriod()
                val existing = shoppingRepository.getShoppingItems().first().associateBy { it.id }
                val conversions = shoppingRepository.getConversions().first()
                val stockList = shoppingRepository.getStockItems().first()
                val stockByIngredientId = stockList.filter { it.ingredientId != null }.associateBy { it.ingredientId!! }
                val stockByName = stockList.associateBy { it.ingredientName.lowercase().trim() }
                val urls = shoppingRepository.getAllStoreUrls().first()
                val stores = shoppingRepository.getStores().first()

                val aggregated = computePeriodNeeds(
                    menuRepository = menuRepository,
                    recipeRepository = recipeRepository,
                    conversions = conversions,
                    start = period.start,
                    end = period.end
                )

                var conflictIndex = 0
                val generated = aggregated.map { ingredient ->
                    val normalizedName = ingredient.name.lowercase().trim()
                    val normalizedUnit = ingredient.unit.lowercase().trim()

                    if (ingredient.isConflict) {
                        val conflictId = "generated:conflict:${ingredient.ingredientId ?: normalizedName}:$normalizedUnit:${conflictIndex++}"
                        ShoppingItemEntity(
                            id = conflictId,
                            ingredientName = ingredient.name.replaceFirstChar { it.uppercase() },
                            quantity = ingredient.quantity.toString(),
                            unit = ingredient.unit,
                            isPurchased = existing[conflictId]?.isPurchased ?: false,
                            periodName = period.label,
                            ingredientId = ingredient.ingredientId,
                            quantityValue = ingredient.quantity,
                            stockAtGeneration = 0.0,
                            minAtGeneration = 0.0,
                            toBuyQuantity = 0.0
                        )
                    } else {
                        val id = "generated:${ingredient.ingredientId ?: normalizedName}:$normalizedUnit"
                        val stockEntity = if (ingredient.ingredientId != null) {
                            stockByIngredientId[ingredient.ingredientId]
                        } else {
                            stockByName[normalizedName]
                        }

                        val currentStock = stockInUnit(stockEntity, ingredient.unit, conversions, ingredient.ingredientId)
                        val configuredMin = stockEntity?.minThreshold ?: 0.0
                        val minThreshold = if (configuredMin > 0.0) {
                            stockInUnit(
                                stockEntity?.copy(currentStock = configuredMin),
                                ingredient.unit,
                                conversions,
                                ingredient.ingredientId
                            )
                        } else {
                            0.0
                        }
                        val needed = ingredient.quantity
                        val toBuy = computeToBuy(needed = needed, current = currentStock, min = minThreshold)

                        ShoppingItemEntity(
                            id = id,
                            ingredientName = ingredient.name.replaceFirstChar { it.uppercase() },
                            quantity = ingredient.quantity.toString(),
                            unit = ingredient.unit,
                            isPurchased = existing[id]?.isPurchased ?: false,
                            periodName = period.label,
                            ingredientId = ingredient.ingredientId,
                            quantityValue = needed,
                            stockAtGeneration = currentStock,
                            minAtGeneration = minThreshold,
                            toBuyQuantity = toBuy
                        )
                    }
                }

                shoppingRepository.replaceGeneratedShoppingItems(generated)
                _uiState.update {
                    it.copy(
                        periodName = period.label,
                        storePlan = buildStorePlan(generated, urls, stores)
                    )
                }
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
            applyPurchaseStockEffect(currentItem, newStatus)
        }
    }

    /**
     * Al marcar un ítem como comprado se suma la cantidad al stock del ingrediente y se
     * registra el movimiento COMPRA. Al desmarcarlo se revierte con COMPRA ANULADA.
     */
    private suspend fun applyPurchaseStockEffect(item: ShoppingItemEntity, purchased: Boolean) {
        if (item.id.contains("conflict")) return
        val conversions = shoppingRepository.getConversions().first()
        val stockList = shoppingRepository.getStockItems().first()
        val stock = stockList.firstOrNull { item.ingredientId != null && it.ingredientId == item.ingredientId }
            ?: stockList.firstOrNull {
                item.ingredientId == null && it.ingredientName.equals(item.ingredientName, ignoreCase = true)
            }
        val now = System.currentTimeMillis()
        val change = if (purchased) {
            planPurchaseStock(stock, item, conversions, now)
        } else {
            planPurchaseRevert(stock, item, conversions, now)
        } ?: return
        shoppingRepository.saveStockItem(change.stock)
        shoppingRepository.addAdjustment(change.adjustment)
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

    /** Registra una URL de producto para un ingrediente y lanza su primera lectura de precio. */
    fun addIngredientUrl(ingredientId: Long, storeId: String, url: String, packageQuantity: Double, packageUnit: String) {
        if (storeId.isBlank() || !url.isValidWebUrl() || packageQuantity <= 0.0 || packageUnit.isBlank()) return
        viewModelScope.launch(dispatcher) {
            val entity = IngredientStoreUrlEntity(
                ingredientId = ingredientId,
                storeId = storeId,
                url = url.trim(),
                packageQuantity = packageQuantity,
                packageUnit = Units.normalize(packageUnit)
            )
            val newId = shoppingRepository.addIngredientStoreUrl(entity)
            val saved = if (newId > 0L) entity.copy(id = newId) else entity
            fetchSingleUrl(saved)
        }
    }

    fun deleteIngredientUrl(urlId: Long) {
        viewModelScope.launch(dispatcher) {
            shoppingRepository.deleteIngredientStoreUrl(urlId)
        }
    }

    private suspend fun fetchSingleUrl(urlEntity: IngredientStoreUrlEntity) {
        val service = priceRefreshService ?: return
        val ingredient = _uiState.value.ingredients.firstOrNull { it.id == urlEntity.ingredientId }
            ?: ingredientRepository?.getById(urlEntity.ingredientId)
        service.refreshOne(urlEntity = urlEntity, ingredient = ingredient, forceRefresh = true)
    }

    /**
     * Recorre todas las URLs de producto registradas y actualiza su precio.
     * Solo las tiendas permitidas por la política de automatización consultan la web;
     * el resto queda marcado como precio manual.
     */
    fun refreshPrices(force: Boolean = true) {
        val service = priceRefreshService ?: return
        viewModelScope.launch(dispatcher) {
            if (_uiState.value.isRefreshingPrices) return@launch
            _uiState.update { it.copy(isRefreshingPrices = true, priceMessage = null) }
            try {
                val summary = service.refreshAll(forceRefresh = force)
                _uiState.update { it.copy(isRefreshingPrices = false, priceMessage = summary.message) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshingPrices = false,
                        priceMessage = "No se pudieron actualizar los precios: ${error.message ?: "error desconocido"}"
                    )
                }
            }
        }
    }
}

private fun String.isValidWebUrl(): Boolean = runCatching {
    val uri = java.net.URI(trim())
    uri.scheme in setOf("http", "https") && !uri.host.isNullOrBlank()
}.getOrDefault(false)
