package com.arpc.shop.core.price

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.ShoppingRepository
import com.arpc.shop.core.units.Units
import kotlinx.coroutines.flow.first

data class PriceRefreshSummary(
    val total: Int = 0,
    val ok: Int = 0,
    val errors: Int = 0,
    val pending: Int = 0
) {
    val message: String
        get() = if (total == 0) {
            "No hay URLs de producto registradas."
        } else {
            "Precios actualizados: $ok correctos, $errors con error, $pending manuales."
        }
}

/**
 * Servicio único que recorre las URLs de producto de los ingredientes, consulta el precio
 * (respetando la política de tiendas automatizables) y guarda el resultado en Room.
 */
class PriceRefreshService(
    private val shoppingRepository: ShoppingRepository,
    private val ingredientRepository: IngredientRepository,
    private val priceFetcher: PriceFetcher
) {

    suspend fun refreshAll(forceRefresh: Boolean = true): PriceRefreshSummary {
        val urls = shoppingRepository.getStoreUrls()
        val conversions = shoppingRepository.getConversions().first()
        val ingredients = ingredientRepository.getAllIngredients().first().associateBy { it.id }

        var ok = 0
        var errors = 0
        var pending = 0
        urls.forEach { url ->
            val updated = fetch(url, ingredients[url.ingredientId], conversions, forceRefresh)
            shoppingRepository.saveIngredientStoreUrl(updated)
            when (updated.lastStatus) {
                "OK" -> ok++
                "ERROR", "NOT_FOUND" -> errors++
                else -> pending++
            }
        }
        return PriceRefreshSummary(total = urls.size, ok = ok, errors = errors, pending = pending)
    }

    suspend fun refreshIngredient(ingredientId: Long, forceRefresh: Boolean = true): PriceRefreshSummary {
        val urls = shoppingRepository.getStoreUrls().filter { it.ingredientId == ingredientId }
        if (urls.isEmpty()) return PriceRefreshSummary()
        val conversions = shoppingRepository.getConversions().first()
        val ingredient = ingredientRepository.getById(ingredientId)

        var ok = 0
        var errors = 0
        var pending = 0
        urls.forEach { url ->
            val updated = fetch(url, ingredient, conversions, forceRefresh)
            shoppingRepository.saveIngredientStoreUrl(updated)
            when (updated.lastStatus) {
                "OK" -> ok++
                "ERROR", "NOT_FOUND" -> errors++
                else -> pending++
            }
        }
        return PriceRefreshSummary(total = urls.size, ok = ok, errors = errors, pending = pending)
    }

    suspend fun refreshOne(
        urlEntity: IngredientStoreUrlEntity,
        ingredient: Ingredient?,
        forceRefresh: Boolean = true
    ): IngredientStoreUrlEntity {
        val conversions = shoppingRepository.getConversions().first()
        val updated = fetch(urlEntity, ingredient, conversions, forceRefresh)
        shoppingRepository.saveIngredientStoreUrl(updated)
        return updated
    }

    private suspend fun fetch(
        urlEntity: IngredientStoreUrlEntity,
        ingredient: Ingredient?,
        conversions: List<com.arpc.shop.core.database.UnitConversionEntity>,
        forceRefresh: Boolean
    ): IngredientStoreUrlEntity {
        val canonicalUnit = Units.fixedBaseFor(ingredient?.canonicalUnit)
        return priceFetcher.fetchPriceForUrl(
            urlEntity = urlEntity,
            canonicalUnit = canonicalUnit,
            conversions = conversions,
            forceRefresh = forceRefresh
        )
    }
}
