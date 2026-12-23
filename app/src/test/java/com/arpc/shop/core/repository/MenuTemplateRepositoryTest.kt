package com.arpc.shop.core.repository

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDao
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayDao
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.MenuMeal
import com.arpc.shop.core.database.MenuMealDao
import com.arpc.shop.core.database.MenuMealWithRecipe
import com.arpc.shop.core.database.MenuWithDays
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class MenuTemplateRepositoryTest {

    private class FakeMenuDao : MenuDao {
        val menus = mutableListOf<Menu>()
        var menuWithDaysMap = mutableMapOf<Long, MenuWithDays>()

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

        override suspend fun getMenusWithDaysInRange(startDate: Long, endDate: Long): List<MenuWithDays> =
            menuWithDaysMap.values.filter { it.menu.startDate <= endDate && it.menu.endDate >= startDate }

        override fun getMenuWithDays(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(menuWithDaysMap[menuId])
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
            if (idx != -1) meals[idx] = meals[idx].copy(recipeId = recipeId)
        }

        override suspend fun deleteByMenuDayId(menuDayId: Long) {
            meals.removeAll { it.menuDayId == menuDayId }
        }

        override fun getPreparationsForDay(today: Long) = MutableStateFlow(emptyList<com.arpc.shop.core.database.MenuMealWithPreparation>())
    }

    @Test
    fun guardarComoPlantilla_savesMenuAsTemplateWithZeroDates() = runBlocking {
        val menuDao = FakeMenuDao()
        val menuDayDao = FakeMenuDayDao()
        val menuMealDao = FakeMenuMealDao()

        val repository = MenuTemplateRepositoryImpl(menuDao, menuDayDao, menuMealDao)

        val originalMenu = Menu(id = 1L, name = "Menú Base", startDate = 1000L, endDate = 2000L, isTemplate = false)
        val day1 = MenuDay(id = 10L, menuId = 1L, date = 1000L, dayOfWeek = 1)
        val meal1 = MenuMeal(id = 100L, menuDayId = 10L, mealType = "almuerzo", recipeId = 55L)

        val menuWithDays = MenuWithDays(
            menu = originalMenu,
            days = listOf(
                MenuDayWithMeals(
                    day = day1,
                    meals = listOf(MenuMealWithRecipe(meal = meal1, recipe = null))
                )
            )
        )
        menuDao.menuWithDaysMap[1L] = menuWithDays

        val templateId = repository.guardarComoPlantilla(1L, "Plantilla Saludable")

        assertEquals(1L, templateId)
        val templateMenu = menuDao.menus.find { it.id == templateId }
        assertNotNull(templateMenu)
        assertTrue(templateMenu!!.isTemplate)
        assertEquals("Plantilla Saludable", templateMenu.name)
        assertEquals(0L, templateMenu.startDate)
    }

    @Test
    fun crearMenuDesdePlantilla_copiesMealsAndSetsNewDates() = runBlocking {
        val menuDao = FakeMenuDao()
        val menuDayDao = FakeMenuDayDao()
        val menuMealDao = FakeMenuMealDao()

        val repository = MenuTemplateRepositoryImpl(menuDao, menuDayDao, menuMealDao)

        val templateMenu = Menu(id = 1L, name = "Plantilla 1", startDate = 0L, endDate = 0L, isTemplate = true)
        val day1 = MenuDay(id = 10L, menuId = 1L, date = 0L, dayOfWeek = 1) // Lunes
        val meal1 = MenuMeal(id = 100L, menuDayId = 10L, mealType = "cena", recipeId = 99L)

        val templateWithDays = MenuWithDays(
            menu = templateMenu,
            days = listOf(
                MenuDayWithMeals(
                    day = day1,
                    meals = listOf(MenuMealWithRecipe(meal = meal1, recipe = null))
                )
            )
        )
        menuDao.menuWithDaysMap[1L] = templateWithDays

        val calStart = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 30) } // Monday 2026-11-30
        val calEnd = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 1) }

        val newMenuId = repository.crearMenuDesdePlantilla(
            templateId = 1L,
            newStartDate = calStart.timeInMillis,
            newEndDate = calEnd.timeInMillis,
            selectedDaysOfWeek = emptyList()
        )

        assertEquals(1L, newMenuId)
        assertEquals(2, menuDayDao.days.size)
        assertTrue(menuMealDao.meals.any { it.recipeId == 99L })
    }

    @Test
    fun twoMondaysRepeatInCalendarOrder() = runBlocking {
        val menus = FakeMenuDao()
        val days = FakeMenuDayDao()
        val meals = FakeMenuMealDao()
        menus.menuWithDaysMap[1L] = MenuWithDays(
            Menu(id = 1, name = "Base", isTemplate = true),
            listOf(2L, 1L).map { id ->
                MenuDayWithMeals(MenuDay(id, 1, id, 1), listOf(
                    MenuMealWithRecipe(MenuMeal(id, id, "cena", id))
                ))
            }
        )
        val date = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 30) }
        val start = date.timeInMillis
        date.add(Calendar.DATE, 14)
        MenuTemplateRepositoryImpl(menus, days, meals)
            .crearMenuDesdePlantilla(1, start, date.timeInMillis, listOf(1), "Nuevo")
        assertEquals(listOf(1L, 2L, 1L), meals.meals.map { it.recipeId })
        assertEquals("Nuevo", menus.menus.single().name)
    }
}
