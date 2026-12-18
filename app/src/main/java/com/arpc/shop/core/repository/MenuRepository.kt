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
import java.util.Calendar

val DEFAULT_MEAL_TYPES = listOf("desayuno", "merienda", "postre", "bebida", "almuerzo", "cena")

interface MenuRepository {
    suspend fun crearMenu(
        name: String,
        startDate: Long,
        endDate: Long,
        selectedDaysOfWeek: List<Int> // 1=Lunes ... 7=Domingo
    ): Long

    fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?>
    fun obtenerTodosLosMenus(): Flow<List<Menu>>
    suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?)
    suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean)
    fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>>
    suspend fun eliminarMenu(menuId: Long)
}

class MenuRepositoryImpl(
    private val menuDao: MenuDao,
    private val menuDayDao: MenuDayDao,
    private val menuMealDao: MenuMealDao,
    private val preparationDao: PreparationDao
) : MenuRepository {

    override suspend fun crearMenu(
        name: String,
        startDate: Long,
        endDate: Long,
        selectedDaysOfWeek: List<Int>
    ): Long {
        val menu = Menu(
            name = name,
            startDate = startDate,
            endDate = endDate,
            isTemplate = false
        )
        val menuId = menuDao.insert(menu)

        // Generate MenuDays for each date in range [startDate, endDate]
        val calendar = Calendar.getInstance().apply {
            timeInMillis = startDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            timeInMillis = endDate
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        while (!calendar.after(endCalendar)) {
            val dateTimestamp = calendar.timeInMillis
            // Convert Calendar DAY_OF_WEEK (Sunday=1, Monday=2... Saturday=7) to 1=Monday...7=Sunday
            val calDay = calendar.get(Calendar.DAY_OF_WEEK)
            val dayOfWeek = if (calDay == Calendar.SUNDAY) 7 else calDay - 1

            if (selectedDaysOfWeek.isEmpty() || selectedDaysOfWeek.contains(dayOfWeek)) {
                val menuDay = MenuDay(
                    menuId = menuId,
                    date = dateTimestamp,
                    dayOfWeek = dayOfWeek
                )
                val dayId = menuDayDao.insert(menuDay)

                val meals = DEFAULT_MEAL_TYPES.map { mealType ->
                    MenuMeal(
                        menuDayId = dayId,
                        mealType = mealType,
                        recipeId = null
                    )
                }
                menuMealDao.insertAll(meals)
            }

            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return menuId
    }

    override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> {
        return menuDao.getMenuWithDays(menuId)
    }

    override fun obtenerTodosLosMenus(): Flow<List<Menu>> {
        return menuDao.getAll()
    }

    override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {
        menuMealDao.updateRecipe(menuMealId, recipeId)
    }

    override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {
        val existing = preparationDao.getByMenuMealId(menuMealId)
        if (existing != null) {
            preparationDao.update(
                existing.copy(
                    confirmed = confirmed,
                    preparedAt = System.currentTimeMillis()
                )
            )
        } else {
            preparationDao.insert(
                Preparation(
                    menuMealId = menuMealId,
                    confirmed = confirmed,
                    preparedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> {
        return menuMealDao.getPreparationsForDay(today)
    }

    override suspend fun eliminarMenu(menuId: Long) {
        menuDao.deleteById(menuId)
    }
}
