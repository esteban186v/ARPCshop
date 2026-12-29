package com.arpc.shop.features.compras

import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

/** Período mensual que se usa para planificar la lista de compras. */
data class ShoppingPeriod(
    val start: Long,
    val end: Long,
    val label: String
)

/** Período de planificación: el mes siguiente completo. */
internal fun nextMonthPeriod(today: LocalDate = LocalDate.now()): ShoppingPeriod {
    val first = today.plusMonths(1).withDayOfMonth(1)
    val last = first.plusMonths(1).minusDays(1)
    val zone = ZoneId.systemDefault()
    val start = first.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = last.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
    val label = first.month.name.lowercase().replaceFirstChar { it.uppercase() } + " " + first.year
    return ShoppingPeriod(start = start, end = end, label = label)
}

/**
 * Recorre los menús planificados (no plantillas) que se solapan con el período y devuelve
 * una fila por cada ingrediente de cada receta asignada a una comida dentro del período.
 */
internal suspend fun collectPlannedIngredientAmounts(
    menuRepository: MenuRepository,
    recipeRepository: RecipeRepository,
    start: Long,
    end: Long
): List<ShoppingIngredientAmount> {
    val amounts = mutableListOf<ShoppingIngredientAmount>()
    val menus = menuRepository.obtenerTodosLosMenus().first()
        .filter { !it.isTemplate && it.endDate >= start && it.startDate <= end }

    menus.forEach { menu ->
        val days = menuRepository.obtenerMenuConDias(menu.id).first()?.days.orEmpty()
        days.filter { it.day.date in start..end }.forEach { dayWithMeals ->
            dayWithMeals.meals.forEach { mealWithRecipe ->
                val recipe = mealWithRecipe.recipe ?: return@forEach
                val full = recipeRepository.getRecipeFull(recipe.id) ?: return@forEach
                full.ingredients.forEach { details ->
                    amounts.add(
                        ShoppingIngredientAmount(
                            name = details.ingredient.name,
                            quantity = details.recipeIngredient.quantity,
                            unit = details.recipeIngredient.unit,
                            ingredientId = details.ingredient.id,
                            canonicalUnit = details.ingredient.canonicalUnit
                        )
                    )
                }
            }
        }
    }
    return amounts
}

/**
 * Necesidad total por ingrediente para un período, ya agregada en unidades fijas
 * (g, ml o unidad). Los ingredientes con unidades no convertibles se devuelven aparte.
 */
internal suspend fun computePeriodNeeds(
    menuRepository: MenuRepository,
    recipeRepository: RecipeRepository,
    conversions: List<UnitConversionEntity>,
    start: Long,
    end: Long
): List<AggregatedShoppingIngredient> {
    val amounts = collectPlannedIngredientAmounts(menuRepository, recipeRepository, start, end)
    return aggregateShoppingIngredients(amounts, conversions)
}
