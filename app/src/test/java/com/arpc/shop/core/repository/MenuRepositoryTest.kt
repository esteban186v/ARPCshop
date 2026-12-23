package com.arpc.shop.core.repository

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDao
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayDao
import com.arpc.shop.core.database.MenuMeal
import com.arpc.shop.core.database.MenuMealDao
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.Preparation
import com.arpc.shop.core.database.PreparationDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class MenuRepositoryTest {

    private class FakeMenuDao : MenuDao {
        val menus = mutableListOf<Menu>()
        val menuWithDaysFlow = MutableStateFlow<MenuWithDays?>(null)

        override suspend fun insert(menu: Menu): Long {
            val id = (menus.size + 1).toLong()
            val created = menu.copy(id = id)
            menus.add(created)
            return id
        }

        override suspend fun update(menu: Menu) {
            val idx = menus.indexOfFirst { it.id == menu.id }
            if (idx != -1) menus[idx] = menu
        }

        override suspend fun delete(menu: Menu) {
            menus.removeAll { it.id == menu.id }
        }

        override suspend fun deleteById(menuId: Long) {
            menus.removeAll { it.id == menuId }
        }

        override suspend fun getById(id: Long): Menu? = menus.find { it.id == id }

        override fun getAll(): Flow<List<Menu>> = MutableStateFlow(menus.filter { !it.isTemplate })

        override fun getAllTemplates(): Flow<List<Menu>> = MutableStateFlow(menus.filter { it.isTemplate })

        override fun getActiveMenusForDate(date: Long): Flow<List<Menu>> = MutableStateFlow(emptyList())

        override suspend fun getMenusWithDaysInRange(startDate: Long, endDate: Long): List<MenuWithDays> = emptyList()

        override fun getMenuWithDays(menuId: Long): Flow<MenuWithDays?> = menuWithDaysFlow
    }

    private class FakeMenuDayDao : MenuDayDao {
        val days = mutableListOf<MenuDay>()

        override suspend fun insert(menuDay: MenuDay): Long {
            val id = (days.size + 1).toLong()
            val created = menuDay.copy(id = id)
            days.add(created)
            return id
        }

        override suspend fun insertAll(menuDays: List<MenuDay>): List<Long> {
            return menuDays.map { insert(it) }
        }

        override suspend fun getByMenuId(menuId: Long): List<MenuDay> = days.filter { it.menuId == menuId }

        override suspend fun deleteByMenuId(menuId: Long) {
            days.removeAll { it.menuId == menuId }
        }
    }

    private class FakeMenuMealDao : MenuMealDao {
        val meals = mutableListOf<MenuMeal>()

        override suspend fun insert(menuMeal: MenuMeal): Long {
            val id = (meals.size + 1).toLong()
            val created = menuMeal.copy(id = id)
            meals.add(created)
            return id
        }

        override suspend fun insertAll(menuMeals: List<MenuMeal>): List<Long> {
            return menuMeals.map { insert(it) }
        }

        override suspend fun getByMenuDayId(menuDayId: Long): List<MenuMeal> = meals.filter { it.menuDayId == menuDayId }

        override suspend fun updateRecipe(menuMealId: Long, recipeId: Long?) {
            val idx = meals.indexOfFirst { it.id == menuMealId }
            if (idx != -1) {
                meals[idx] = meals[idx].copy(recipeId = recipeId)
            }
        }

        override suspend fun deleteByMenuDayId(menuDayId: Long) {
            meals.removeAll { it.menuDayId == menuDayId }
        }

        override fun getPreparationsForDay(today: Long): Flow<List<MenuMealWithPreparation>> = MutableStateFlow(emptyList())
    }

    private class FakePreparationDao : PreparationDao {
        override fun observeMenu(menuId: Long) = kotlinx.coroutines.flow.flowOf(emptyList<Preparation>())
        val preparations = mutableListOf<Preparation>()

        override suspend fun insert(preparation: Preparation): Long {
            val id = (preparations.size + 1).toLong()
            val created = preparation.copy(id = id)
            preparations.add(created)
            return id
        }

        override suspend fun update(preparation: Preparation) {
            val idx = preparations.indexOfFirst { it.id == preparation.id }
            if (idx != -1) preparations[idx] = preparation
        }

        override suspend fun getByMenuMealId(menuMealId: Long): Preparation? = preparations.find { it.menuMealId == menuMealId }

        override suspend fun deleteByMenuMealId(menuMealId: Long) {
            preparations.removeAll { it.menuMealId == menuMealId }
        }
    }

    @Test
    fun crearMenu_generatesDaysAndMeals() = runBlocking {
        val menuDao = FakeMenuDao()
        val menuDayDao = FakeMenuDayDao()
        val menuMealDao = FakeMenuMealDao()
        val preparationDao = FakePreparationDao()

        val repository = MenuRepositoryImpl(menuDao, menuDayDao, menuMealDao, preparationDao)

        val calStart = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 1) }
        val calEnd = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 3) }

        val menuId = repository.crearMenu(
            name = "Menú Diciembre",
            startDate = calStart.timeInMillis,
            endDate = calEnd.timeInMillis,
            selectedDaysOfWeek = emptyList()
        )

        assertEquals(1L, menuId)
        assertEquals(3, menuDayDao.days.size)
        assertEquals(18, menuMealDao.meals.size)
    }

    @Test
    fun asignarRecetaAComida_updatesMealRecipeId() = runBlocking {
        val menuDao = FakeMenuDao()
        val menuDayDao = FakeMenuDayDao()
        val menuMealDao = FakeMenuMealDao()
        val preparationDao = FakePreparationDao()

        val repository = MenuRepositoryImpl(menuDao, menuDayDao, menuMealDao, preparationDao)

        val mealId = menuMealDao.insert(MenuMeal(menuDayId = 1L, mealType = "almuerzo"))
        repository.asignarRecetaAComida(mealId, 42L)

        val updatedMeal = menuMealDao.meals.find { it.id == mealId }
        assertNotNull(updatedMeal)
        assertEquals(42L, updatedMeal?.recipeId)
    }

    @Test
    fun confirmarPreparacion_insertsAndUpdatesPreparation() = runBlocking {
        val menuDao = FakeMenuDao()
        val menuDayDao = FakeMenuDayDao()
        val menuMealDao = FakeMenuMealDao()
        val preparationDao = FakePreparationDao()

        val repository = MenuRepositoryImpl(menuDao, menuDayDao, menuMealDao, preparationDao)

        repository.confirmarPreparacion(menuMealId = 1L, confirmed = true)
        val prep1 = preparationDao.getByMenuMealId(1L)
        assertNotNull(prep1)
        assertTrue(prep1!!.confirmed)

        repository.confirmarPreparacion(menuMealId = 1L, confirmed = false)
        val prep2 = preparationDao.getByMenuMealId(1L)
        assertEquals(false, prep2!!.confirmed)
    }
}
