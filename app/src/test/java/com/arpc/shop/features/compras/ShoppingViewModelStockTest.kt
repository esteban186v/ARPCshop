package com.arpc.shop.features.compras

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.MenuMeal
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.MenuMealWithRecipe
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.PriceObservationEntity
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeIngredient
import com.arpc.shop.core.database.RecipeIngredientWithDetails
import com.arpc.shop.core.database.RecipeStep
import com.arpc.shop.core.database.RecipeWithVariants
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StockAdjustmentEntity
import com.arpc.shop.core.database.StockItemEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.RecipeRepository
import com.arpc.shop.core.repository.ShoppingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ShoppingViewModelStockTest {

    private class FakeMenuRepository(
        private val menuWithDays: MenuWithDays
    ) : MenuRepository {
        override suspend fun crearMenu(name: String, startDate: Long, endDate: Long, selectedDaysOfWeek: List<Int>): Long = 1L
        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(menuWithDays)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(listOf(menuWithDays.menu))
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {}
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> = MutableStateFlow(emptyList())
        override suspend fun eliminarMenu(menuId: Long) {}
    }

    private class FakeRecipeRepository(
        private val recipeFullMap: Map<Long, RecipeFull>
    ) : RecipeRepository {
        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 1L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {}
        override suspend fun getRecipeById(id: Long): Recipe? = recipeFullMap[id]?.recipe
        override suspend fun getRecipeFull(id: Long): RecipeFull? = recipeFullMap[id]
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(recipeFullMap.values.map { it.recipe })
        override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    private class FakeShoppingRepository(
        val initialStock: List<StockItemEntity> = emptyList()
    ) : ShoppingRepository {
        val savedItems = MutableStateFlow<List<ShoppingItemEntity>>(emptyList())
        val stockItems = MutableStateFlow(initialStock)
        val conversions = listOf(
            UnitConversionEntity(id = 1, fromUnit = "kg", toUnit = "g", factor = 1000.0, ingredientId = null),
            UnitConversionEntity(id = 2, fromUnit = "g", toUnit = "g", factor = 1.0, ingredientId = null)
        )

        override fun getShoppingItems(): Flow<List<ShoppingItemEntity>> = savedItems
        override suspend fun saveShoppingItems(items: List<ShoppingItemEntity>) { savedItems.value = items }
        override suspend fun updatePurchasedStatus(id: String, isPurchased: Boolean) {
            savedItems.value = savedItems.value.map { if (it.id == id) it.copy(isPurchased = isPurchased) else it }
        }
        override suspend fun clearShoppingList() { savedItems.value = emptyList() }
        override suspend fun replaceGeneratedShoppingItems(items: List<ShoppingItemEntity>) { savedItems.value = items }
        override fun getStockItems(): Flow<List<StockItemEntity>> = stockItems
        override suspend fun saveStockItem(item: StockItemEntity) {}
        override suspend fun updateStockQuantity(id: String, newStock: Double) {}
        override suspend fun updateStockMinThreshold(id: String, minThreshold: Double) {}
        override suspend fun getAdjustments(stockItemId: String): List<StockAdjustmentEntity> = emptyList()
        override suspend fun addAdjustment(adjustment: StockAdjustmentEntity) {}
        override suspend fun revertAdjustment(adjustmentId: String, stockItemId: String, currentStock: Double, amountToRevert: Double) {}
        override fun getStores(): Flow<List<StoreEntity>> = MutableStateFlow(emptyList())
        override suspend fun addStore(store: StoreEntity) {}
        override fun getPriceObservations(): Flow<List<PriceObservationEntity>> = MutableStateFlow(emptyList())
        override suspend fun addPriceObservation(price: PriceObservationEntity) {}
        override fun getConversions(): Flow<List<UnitConversionEntity>> = MutableStateFlow(conversions)
        override fun getUrlsForIngredientFlow(ingredientId: Long): Flow<List<IngredientStoreUrlEntity>> = MutableStateFlow(emptyList())
        override suspend fun addIngredientStoreUrl(urlEntity: IngredientStoreUrlEntity): Long = 1L
        override suspend fun deleteIngredientStoreUrl(id: Long) {}
    }

    @Test
    fun loadMonthlyShoppingList_itemWithStock200AndNeeded1000_exposesToBuy800AndStockSnapshot200() = runBlocking {
        val today = LocalDate.now()
        val firstOfNextMonth = today.plusMonths(1).withDayOfMonth(1)
        val zone = ZoneId.systemDefault()
        val dayTimestamp = firstOfNextMonth.atStartOfDay(zone).toInstant().toEpochMilli() + 1000L

        val ingredientHarina = Ingredient(id = 10L, name = "Harina", canonicalUnit = "g", unitFamily = "masa")

        val recipe = Recipe(id = 1L, name = "Pan", category = "almuerzo", difficulty = "facil", prepTimeMinutes = 30)
        val recipeFull = RecipeFull(
            recipe = recipe,
            ingredients = listOf(
                RecipeIngredientWithDetails(
                    recipeIngredient = RecipeIngredient(id = 1L, recipeId = 1L, ingredientId = 10L, quantity = "1", unit = "kg"),
                    ingredient = ingredientHarina
                )
            ),
            steps = listOf(RecipeStep(id = 1L, recipeId = 1L, orderIndex = 1, text = "Paso 1"))
        )

        val menu = Menu(
            id = 50L,
            name = "Menú Próximo Mes",
            startDate = dayTimestamp,
            endDate = dayTimestamp + 2 * 24 * 60 * 60 * 1000L,
            isTemplate = false
        )
        val day = MenuDay(id = 500L, menuId = 50L, date = dayTimestamp, dayOfWeek = 1)
        val meals = listOf(
            MenuMealWithRecipe(meal = MenuMeal(id = 5001L, menuDayId = 500L, mealType = "almuerzo", recipeId = 1L), recipe = recipe)
        )
        val menuWithDays = MenuWithDays(menu = menu, days = listOf(MenuDayWithMeals(day = day, meals = meals)))

        val stockItem = StockItemEntity(
            id = "st_10",
            ingredientName = "Harina",
            currentStock = 200.0,
            unit = "g",
            minThreshold = 0.0,
            ingredientId = 10L
        )

        val menuRepo = FakeMenuRepository(menuWithDays)
        val recipeRepo = FakeRecipeRepository(mapOf(1L to recipeFull))
        val shoppingRepo = FakeShoppingRepository(listOf(stockItem))

        val viewModel = ShoppingViewModel(menuRepo, recipeRepo, shoppingRepo, Dispatchers.Unconfined)

        viewModel.loadMonthlyShoppingList()

        val items = viewModel.uiState.value.items
        assertEquals(1, items.size)
        assertEquals("Harina", items[0].ingredientName)
        assertEquals(200.0, items[0].stockAtGeneration, 0.001)
        assertEquals(800.0, items[0].toBuyQuantity, 0.001)
    }

    @Test
    fun loadMonthlyShoppingList_conflictItemDoesNotReceiveToBuyQuantity() = runBlocking {
        val today = LocalDate.now()
        val firstOfNextMonth = today.plusMonths(1).withDayOfMonth(1)
        val zone = ZoneId.systemDefault()
        val dayTimestamp = firstOfNextMonth.atStartOfDay(zone).toInstant().toEpochMilli() + 1000L

        val ingredientAceite = Ingredient(id = 20L, name = "Aceite", canonicalUnit = null ?: "", unitFamily = "volumen")

        val recipe = Recipe(id = 2L, name = "Fritura", category = "almuerzo", difficulty = "facil", prepTimeMinutes = 20)
        val recipeFull = RecipeFull(
            recipe = recipe,
            ingredients = listOf(
                RecipeIngredientWithDetails(
                    recipeIngredient = RecipeIngredient(id = 2L, recipeId = 2L, ingredientId = 20L, quantity = "2", unit = "cucharadas"),
                    ingredient = ingredientAceite
                )
            ),
            steps = listOf(RecipeStep(id = 1L, recipeId = 2L, orderIndex = 1, text = "Paso 1"))
        )

        val menu = Menu(
            id = 51L,
            name = "Menú Próximo Mes",
            startDate = dayTimestamp,
            endDate = dayTimestamp + 2 * 24 * 60 * 60 * 1000L,
            isTemplate = false
        )
        val day = MenuDay(id = 501L, menuId = 51L, date = dayTimestamp, dayOfWeek = 1)
        val meals = listOf(
            MenuMealWithRecipe(meal = MenuMeal(id = 5003L, menuDayId = 501L, mealType = "almuerzo", recipeId = 2L), recipe = recipe)
        )
        val menuWithDays = MenuWithDays(menu = menu, days = listOf(MenuDayWithMeals(day = day, meals = meals)))

        val menuRepo = FakeMenuRepository(menuWithDays)
        val recipeRepo = FakeRecipeRepository(mapOf(2L to recipeFull))
        val shoppingRepo = FakeShoppingRepository()

        val viewModel = ShoppingViewModel(menuRepo, recipeRepo, shoppingRepo, Dispatchers.Unconfined)

        viewModel.loadMonthlyShoppingList()

        val items = viewModel.uiState.value.items
        assertEquals(1, items.size)
        assertEquals(0.0, items[0].toBuyQuantity, 0.001)
    }
}
