package com.arpc.shop.core.repository

import androidx.room.withTransaction
import com.arpc.shop.core.database.AppDatabase
import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDao
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayDao
import com.arpc.shop.core.database.MenuMeal
import com.arpc.shop.core.database.MenuMealDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

interface MenuTemplateRepository {
    suspend fun guardarComoPlantilla(menuId: Long, templateName: String): Long
    fun listarPlantillas(): Flow<List<Menu>>
    suspend fun crearMenuDesdePlantilla(
        templateId: Long,
        newStartDate: Long,
        newEndDate: Long,
        selectedDaysOfWeek: List<Int>,
        newName: String? = null
    ): Long

    suspend fun crearMenuDesdePlantillaEnFechas(
        templateId: Long,
        dateToTemplateDayIndex: List<Pair<Long, Int>>,
        newName: String
    ): Long
}

class MenuTemplateRepositoryImpl(
    private val menuDao: MenuDao,
    private val menuDayDao: MenuDayDao,
    private val menuMealDao: MenuMealDao,
    private val database: AppDatabase? = null
) : MenuTemplateRepository {

    private suspend fun atomic(block: suspend () -> Long): Long =
        database?.withTransaction(block) ?: block()

    override suspend fun guardarComoPlantilla(menuId: Long, templateName: String): Long = atomic {
        val originalMenuWithDays = menuDao.getMenuWithDays(menuId).firstOrNull()
            ?: return@atomic 0L

        val templateMenu = Menu(
            name = templateName,
            startDate = 0L,
            endDate = 0L,
            isTemplate = true
        )
        val templateId = menuDao.insert(templateMenu)

        for (dayWithMeals in originalMenuWithDays.days) {
            val templateDay = MenuDay(
                menuId = templateId,
                date = dayWithMeals.day.date,
                dayOfWeek = dayWithMeals.day.dayOfWeek
            )
            val newDayId = menuDayDao.insert(templateDay)

            val templateMeals = dayWithMeals.meals.map { mealWithRecipe ->
                MenuMeal(
                    menuDayId = newDayId,
                    mealType = mealWithRecipe.meal.mealType,
                    recipeId = mealWithRecipe.meal.recipeId
                )
            }
            if (templateMeals.isNotEmpty()) {
                menuMealDao.insertAll(templateMeals)
            }
        }

        templateId
    }

    override fun listarPlantillas(): Flow<List<Menu>> {
        return menuDao.getAllTemplates()
    }

    override suspend fun crearMenuDesdePlantilla(
        templateId: Long,
        newStartDate: Long,
        newEndDate: Long,
        selectedDaysOfWeek: List<Int>,
        newName: String?
    ): Long = atomic {
        val templateMenuWithDays = menuDao.getMenuWithDays(templateId).firstOrNull()
            ?: return@atomic 0L

        val newMenu = Menu(
            name = newName ?: templateMenuWithDays.menu.name,
            startDate = newStartDate,
            endDate = newEndDate,
            isTemplate = false
        )
        val newMenuId = menuDao.insert(newMenu)

        val templateDayMap = templateMenuWithDays.days
            .sortedWith(compareBy({ it.day.date }, { it.day.id }))
            .groupBy { it.day.dayOfWeek }
        val occurrences = IntArray(8)

        val calendar = Calendar.getInstance().apply {
            timeInMillis = newStartDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            timeInMillis = newEndDate
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        while (!calendar.after(endCalendar)) {
            val dateTimestamp = calendar.timeInMillis
            val calDay = calendar.get(Calendar.DAY_OF_WEEK)
            val dayOfWeek = if (calDay == Calendar.SUNDAY) 7 else calDay - 1

            if (selectedDaysOfWeek.isEmpty() || selectedDaysOfWeek.contains(dayOfWeek)) {
                val menuDay = MenuDay(
                    menuId = newMenuId,
                    date = dateTimestamp,
                    dayOfWeek = dayOfWeek
                )
                val dayId = menuDayDao.insert(menuDay)

                val templateDayWithMeals = templateDayMap[dayOfWeek]?.let { sequence ->
                    sequence[occurrences[dayOfWeek]++ % sequence.size]
                }
                if (templateDayWithMeals != null && templateDayWithMeals.meals.isNotEmpty()) {
                    val meals = templateDayWithMeals.meals.map { mealWithRecipe ->
                        MenuMeal(
                            menuDayId = dayId,
                            mealType = mealWithRecipe.meal.mealType,
                            recipeId = mealWithRecipe.meal.recipeId
                        )
                    }
                    menuMealDao.insertAll(meals)
                } else {
                    val defaultMeals = DEFAULT_MEAL_TYPES.map { mealType ->
                        MenuMeal(
                            menuDayId = dayId,
                            mealType = mealType,
                            recipeId = null
                        )
                    }
                    menuMealDao.insertAll(defaultMeals)
                }
            }

            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        newMenuId
    }

    override suspend fun crearMenuDesdePlantillaEnFechas(
        templateId: Long,
        dateToTemplateDayIndex: List<Pair<Long, Int>>,
        newName: String
    ): Long = atomic {
        if (dateToTemplateDayIndex.isEmpty()) return@atomic 0L

        val templateMenuWithDays = menuDao.getMenuWithDays(templateId).firstOrNull()
            ?: return@atomic 0L

        val sortedTemplateDays = templateMenuWithDays.days
            .sortedWith(compareBy({ it.day.date }, { it.day.id }))

        val minDate = dateToTemplateDayIndex.minOf { it.first }
        val maxDate = dateToTemplateDayIndex.maxOf { it.first }

        val newMenu = Menu(
            name = newName,
            startDate = minDate,
            endDate = maxDate,
            isTemplate = false
        )
        val newMenuId = menuDao.insert(newMenu)

        for ((exactDate, templateDayIndex) in dateToTemplateDayIndex) {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = exactDate
            }
            val calDay = calendar.get(Calendar.DAY_OF_WEEK)
            val dayOfWeek = if (calDay == Calendar.SUNDAY) 7 else calDay - 1

            val menuDay = MenuDay(
                menuId = newMenuId,
                date = exactDate,
                dayOfWeek = dayOfWeek
            )
            val dayId = menuDayDao.insert(menuDay)

            val templateDayWithMeals = if (sortedTemplateDays.isNotEmpty()) {
                val safeIndex = ((templateDayIndex % sortedTemplateDays.size) + sortedTemplateDays.size) % sortedTemplateDays.size
                sortedTemplateDays[safeIndex]
            } else null

            if (templateDayWithMeals != null && templateDayWithMeals.meals.isNotEmpty()) {
                val meals = templateDayWithMeals.meals.map { mealWithRecipe ->
                    MenuMeal(
                        menuDayId = dayId,
                        mealType = mealWithRecipe.meal.mealType,
                        recipeId = mealWithRecipe.meal.recipeId
                    )
                }
                menuMealDao.insertAll(meals)
            } else {
                val defaultMeals = DEFAULT_MEAL_TYPES.map { mealType ->
                    MenuMeal(
                        menuDayId = dayId,
                        mealType = mealType,
                        recipeId = null
                    )
                }
                menuMealDao.insertAll(defaultMeals)
            }
        }

        newMenuId
    }
}
