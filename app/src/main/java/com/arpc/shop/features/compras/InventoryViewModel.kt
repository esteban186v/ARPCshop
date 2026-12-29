package com.arpc.shop.features.compras

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.StockAdjustmentEntity
import com.arpc.shop.core.database.StockItemEntity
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InventoryStockItemUi(
    val id: String,
    val ingredientName: String,
    val currentStock: Double,
    val unit: String,
    val minThreshold: Double,
    val ingredientId: Long?,
    val canonicalUnit: String,
    val monthlyNeeded: Double?,
    val monthlyNeededUnit: String?,
    val history: List<StockAdjustmentEntity>,
    val urlCount: Int,
    val bestStoreName: String?,
    val bestUnitPrice: Double?,
    val isLowStock: Boolean
)

data class InventoryUiState(
    val items: List<InventoryStockItemUi> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val stores: List<StoreEntity> = emptyList(),
    val storeUrls: List<IngredientStoreUrlEntity> = emptyList(),
    val conversions: List<UnitConversionEntity> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshingPrices: Boolean = false,
    val message: String? = null
)

private data class InventorySources(
    val stock: List<StockItemEntity>,
    val ingredients: List<Ingredient>,
    val stores: List<StoreEntity>,
    val urls: List<IngredientStoreUrlEntity>,
    val conversions: List<UnitConversionEntity>
)

/**
 * Inventario real: lee el stock de Room, registra ajustes en el historial y permite
 * editar el mínimo (0 = sin mínimo configurado), prellenarlo con la necesidad del mes
 * y gestionar las URLs de precio por tienda.
 */
class InventoryViewModel(
    private val shoppingRepository: ShoppingRepository,
    private val ingredientRepository: IngredientRepository,
    private val menuRepository: MenuRepository,
    private val recipeRepository: RecipeRepository,
    private val priceRefreshService: PriceRefreshService,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(dispatcher) {
            combine(
                shoppingRepository.getStockItems(),
                ingredientRepository.getAllIngredients(),
                shoppingRepository.getStores(),
                shoppingRepository.getAllStoreUrls(),
                shoppingRepository.getConversions()
            ) { stock, ingredients, stores, urls, conversions ->
                InventorySources(stock, ingredients, stores, urls, conversions)
            }.collectLatest { sources ->
                rebuild(sources)
            }
        }
    }

    private suspend fun rebuild(sources: InventorySources) {
        val period = nextMonthPeriod()
        val needs = runCatching {
            computePeriodNeeds(menuRepository, recipeRepository, sources.conversions, period.start, period.end)
        }.getOrDefault(emptyList())
        val needsByIngredient = needs
            .filter { !it.isConflict && it.ingredientId != null }
            .associateBy { it.ingredientId!! }
        val ingredientsById = sources.ingredients.associateBy { it.id }
        val storeNames = sources.stores.associate { it.id to it.name }

        val items = sources.stock.map { stock ->
            val need = stock.ingredientId?.let { needsByIngredient[it] }
            val urls = sources.urls.filter { stock.ingredientId != null && it.ingredientId == stock.ingredientId }
            val cheapest = cheapestOption(urls)
            InventoryStockItemUi(
                id = stock.id,
                ingredientName = stock.ingredientName,
                currentStock = stock.currentStock,
                unit = stock.unit,
                minThreshold = stock.minThreshold,
                ingredientId = stock.ingredientId,
                canonicalUnit = stock.ingredientId?.let { ingredientsById[it]?.canonicalUnit }
                    ?.let { Units.fixedBaseFor(it) }
                    ?: Units.baseUnitFor(stock.unit)
                    ?: stock.unit,
                monthlyNeeded = need?.quantity,
                monthlyNeededUnit = need?.unit,
                history = shoppingRepository.getAdjustments(stock.id),
                urlCount = urls.size,
                bestStoreName = cheapest?.let { opt -> storeNames[opt.storeId] ?: opt.storeId },
                bestUnitPrice = cheapest?.lastUnitPrice,
                isLowStock = stock.minThreshold > 0.0 && stock.currentStock < stock.minThreshold
            )
        }

        _uiState.update {
            it.copy(
                items = items,
                ingredients = sources.ingredients,
                stores = sources.stores,
                storeUrls = sources.urls,
                conversions = sources.conversions,
                isLoading = false
            )
        }
    }

    /** Registra stock (o suma al existente) para un ingrediente. */
    fun addStock(ingredientId: Long?, ingredientName: String, quantity: Double, unit: String) {
        val cleanName = ingredientName.trim()
        if (cleanName.isEmpty() || quantity <= 0.0 || !quantity.isFinite()) return
        viewModelScope.launch(dispatcher) {
            val now = System.currentTimeMillis()
            val existing = shoppingRepository.getStockItems().first().firstOrNull {
                if (ingredientId != null) it.ingredientId == ingredientId
                else it.ingredientId == null && it.ingredientName.equals(cleanName, ignoreCase = true)
            }

            if (existing != null) {
                val delta = Units.convert(quantity, unit, existing.unit, shoppingRepository.getConversions().first(), ingredientId)
                if (delta == null) {
                    _uiState.update { it.copy(message = "No se pudo convertir «$unit» a «${existing.unit}».") }
                    return@launch
                }
                shoppingRepository.updateStockQuantity(existing.id, (existing.currentStock + delta).coerceAtLeast(0.0))
                shoppingRepository.addAdjustment(
                    StockAdjustmentEntity(
                        id = "adj_carga_$now",
                        stockItemId = existing.id,
                        amount = delta,
                        origin = "Carga de stock",
                        dateTimestamp = now
                    )
                )
            } else {
                val baseUnit = Units.baseUnitFor(unit) ?: Units.normalize(unit)
                val value = Units.convert(quantity, unit, baseUnit) ?: quantity
                val slug = ingredientId?.toString()
                    ?: cleanName.lowercase().replace(Regex("\\s+"), "_")
                val newStock = StockItemEntity(
                    id = "stock_$slug",
                    ingredientName = cleanName.replaceFirstChar { it.uppercase() },
                    currentStock = value,
                    unit = baseUnit,
                    minThreshold = 0.0,
                    ingredientId = ingredientId
                )
                shoppingRepository.saveStockItem(newStock)
                shoppingRepository.addAdjustment(
                    StockAdjustmentEntity(
                        id = "adj_inicial_$now",
                        stockItemId = newStock.id,
                        amount = value,
                        origin = "Stock inicial",
                        dateTimestamp = now
                    )
                )
                if (ingredientId != null) {
                    ingredientRepository.ensureCanonicalUnit(ingredientId, baseUnit)
                }
            }
        }
    }

    /** Ajuste manual (+/-) con motivo registrado en el historial. */
    fun adjustStock(stockId: String, delta: Double, origin: String) {
        if (delta == 0.0 || !delta.isFinite()) return
        viewModelScope.launch(dispatcher) {
            val stock = shoppingRepository.getStockItems().first().firstOrNull { it.id == stockId } ?: return@launch
            val newStock = (stock.currentStock + delta).coerceAtLeast(0.0)
            shoppingRepository.updateStockQuantity(stockId, newStock)
            shoppingRepository.addAdjustment(
                StockAdjustmentEntity(
                    id = "adj_${System.currentTimeMillis()}",
                    stockItemId = stockId,
                    amount = delta,
                    origin = origin.trim().ifEmpty { "Ajuste manual" },
                    dateTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    /** Guarda el mínimo deseado. 0 significa "sin mínimo configurado". */
    fun setMinThreshold(stockId: String, value: Double) {
        if (value < 0.0 || !value.isFinite()) return
        viewModelScope.launch(dispatcher) {
            val now = System.currentTimeMillis()
            shoppingRepository.updateStockMinThreshold(stockId, value)
            shoppingRepository.addAdjustment(
                StockAdjustmentEntity(
                    id = "adj_min_$now",
                    stockItemId = stockId,
                    amount = 0.0,
                    origin = "AJUSTE (mínimo)",
                    dateTimestamp = now
                )
            )
        }
    }

    fun refreshPrices() {
        viewModelScope.launch(dispatcher) {
            if (_uiState.value.isRefreshingPrices) return@launch
            if (_uiState.value.storeUrls.isEmpty()) {
                _uiState.update { it.copy(message = "No hay URLs de producto registradas. Añade una URL en un ingrediente.") }
                return@launch
            }
            _uiState.update { it.copy(isRefreshingPrices = true, message = null) }
            try {
                val summary = priceRefreshService.refreshAll(forceRefresh = true)
                _uiState.update { it.copy(isRefreshingPrices = false, message = summary.message) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshingPrices = false,
                        message = "No se pudieron actualizar los precios: ${error.message ?: "error desconocido"}"
                    )
                }
            }
        }
    }

    fun addIngredientUrl(ingredientId: Long, storeId: String, url: String, packageQuantity: Double, packageUnit: String) {
        if (storeId.isBlank() || packageQuantity <= 0.0 || packageUnit.isBlank()) return
        val validUrl = runCatching {
            val uri = java.net.URI(url.trim())
            uri.scheme in setOf("http", "https") && !uri.host.isNullOrBlank()
        }.getOrDefault(false)
        if (!validUrl) {
            _uiState.update { it.copy(message = "La URL debe empezar por http:// o https://") }
            return
        }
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
            val ingredient = ingredientRepository.getById(ingredientId)
            runCatching {
                priceRefreshService.refreshOne(urlEntity = saved, ingredient = ingredient, forceRefresh = true)
            }
        }
    }

    fun deleteIngredientUrl(urlId: Long) {
        viewModelScope.launch(dispatcher) {
            shoppingRepository.deleteIngredientStoreUrl(urlId)
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
