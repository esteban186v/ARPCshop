package com.arpc.shop.features.planificador

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.MenuTemplateRepository
import com.arpc.shop.features.planificador.template.normalizeToLocalMidnight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuFormViewModelTest {

    private class FakeMenuRepository(
        private val menuWithDaysToReturn: MenuWithDays? = null
    ) : MenuRepository {
        var createdMenuName: String? = null
        var createdStartDate: Long? = null
        var createdEndDate: Long? = null
        var createdDays: List<Int>? = null

        override suspend fun crearMenu(
            name: String,
            startDate: Long,
            endDate: Long,
            selectedDaysOfWeek: List<Int>
        ): Long {
            createdMenuName = name
            createdStartDate = startDate
            createdEndDate = endDate
            createdDays = selectedDaysOfWeek
            return 1L
        }

        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(menuWithDaysToReturn)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {}
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> = MutableStateFlow(emptyList())
        override suspend fun eliminarMenu(menuId: Long) {}
    }

    private class FakeMenuTemplateRepository : MenuTemplateRepository {
        var createdFromTemplateId: Long? = null
        var createdStartDate: Long? = null
        var createdEndDate: Long? = null
        var createdDays: List<Int>? = null
        var createdName: String? = null

        override suspend fun guardarComoPlantilla(menuId: Long, templateName: String): Long = 1L
        override fun listarPlantillas(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun crearMenuDesdePlantilla(
            templateId: Long,
            newStartDate: Long,
            newEndDate: Long,
            selectedDaysOfWeek: List<Int>,
            newName: String?
        ): Long {
            createdFromTemplateId = templateId
            createdStartDate = newStartDate
            createdEndDate = newEndDate
            createdDays = selectedDaysOfWeek
            createdName = newName
            return 10L
        }
    }

    @Test
    fun saveMenu_blankName_showsError() = runBlocking {
        val repo = FakeMenuRepository()
        val viewModel = MenuFormViewModel(repo, Dispatchers.Unconfined)

        viewModel.updateName("")
        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isNotEmpty())
        assertEquals(false, savedCalled)
    }

    @Test
    fun saveMenu_endDateBeforeStartDate_showsError() = runBlocking {
        val repo = FakeMenuRepository()
        val viewModel = MenuFormViewModel(repo, Dispatchers.Unconfined)

        viewModel.updateName("Menú Test")
        viewModel.updateStartDate(1000000L)
        viewModel.updateEndDate(500000L)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isNotEmpty())
        assertEquals(false, savedCalled)
    }

    @Test
    fun saveMenu_emptyDays_showsError() = runBlocking {
        val repo = FakeMenuRepository()
        val viewModel = MenuFormViewModel(repo, Dispatchers.Unconfined)

        viewModel.updateName("Menú Test")
        viewModel.updateStartDate(1000000L)
        viewModel.updateEndDate(2000000L)
        // Clear all days
        listOf(1, 2, 3, 4, 5, 6, 7).forEach { viewModel.toggleDay(it) }

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isNotEmpty())
        assertEquals(false, savedCalled)
    }

    @Test
    fun saveMenu_validInput_createsMenuAndSaves() = runBlocking {
        val repo = FakeMenuRepository()
        val viewModel = MenuFormViewModel(repo, Dispatchers.Unconfined)

        val start = calendarDay(System.currentTimeMillis())
        val end = calendarDay(start, 6)

        viewModel.updateName("Menú Semanal")
        viewModel.updateStartDate(start)
        viewModel.updateEndDate(end)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isEmpty())
        assertEquals(true, savedCalled)
        assertEquals("Menú Semanal", repo.createdMenuName)
        assertEquals(start, repo.createdStartDate)
        assertEquals(end, repo.createdEndDate)
    }

    @Test
    fun openForm_templateMode_preloadsTemplateSource() = runBlocking {
        val menu = Menu(id = 5L, name = "Plantilla Verano", isTemplate = true)
        val day1 = MenuDay(id = 1L, menuId = 5L, date = 0L, dayOfWeek = 1)
        val dayWithMeals = MenuDayWithMeals(day = day1, meals = emptyList())
        val menuWithDays = MenuWithDays(menu = menu, days = listOf(dayWithMeals))

        val menuRepo = FakeMenuRepository(menuWithDays)
        val templateRepo = FakeMenuTemplateRepository()
        val viewModel = MenuFormViewModel(menuRepo, Dispatchers.Unconfined, templates = templateRepo)

        viewModel.openForm(5L)

        val state = viewModel.uiState.value
        assertEquals("Plantilla Verano", state.source)
        assertEquals(5L, state.templateId)
        assertEquals(1, state.templateDayCount)
    }

    @Test
    fun saveMenu_templateMode_invokesCrearMenuDesdePlantilla() = runBlocking {
        val menu = Menu(id = 5L, name = "Plantilla Verano", isTemplate = true)
        val day1 = MenuDay(id = 1L, menuId = 5L, date = 0L, dayOfWeek = 1)
        val dayWithMeals = MenuDayWithMeals(day = day1, meals = emptyList())
        val menuWithDays = MenuWithDays(menu = menu, days = listOf(dayWithMeals))

        val menuRepo = FakeMenuRepository(menuWithDays)
        val templateRepo = FakeMenuTemplateRepository()
        val viewModel = MenuFormViewModel(menuRepo, Dispatchers.Unconfined, templates = templateRepo)

        val start = calendarDay(System.currentTimeMillis())
        val end = calendarDay(start, 6)

        viewModel.openForm(5L)
        viewModel.updateName("Nuevo Menú Verano")
        viewModel.updateStartDate(start)
        viewModel.updateEndDate(end)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isEmpty())
        assertEquals(true, savedCalled)
        assertEquals(5L, templateRepo.createdFromTemplateId)
        assertEquals(start, templateRepo.createdStartDate)
        assertEquals(end, templateRepo.createdEndDate)
    }

    @Test
    fun saveMenu_templateModeWithSelectedDates_mapsCyclicallyToTemplateDays() = runBlocking {
        val menu = Menu(id = 5L, name = "Plantilla 3 Días", isTemplate = true)
        val day1 = MenuDay(id = 1L, menuId = 5L, date = 0L, dayOfWeek = 1)
        val day2 = MenuDay(id = 2L, menuId = 5L, date = 0L, dayOfWeek = 2)
        val day3 = MenuDay(id = 3L, menuId = 5L, date = 0L, dayOfWeek = 3)
        val days = listOf(
            MenuDayWithMeals(day = day1, meals = emptyList()),
            MenuDayWithMeals(day = day2, meals = emptyList()),
            MenuDayWithMeals(day = day3, meals = emptyList())
        )
        val menuWithDays = MenuWithDays(menu = menu, days = days)
        val menuRepo = FakeMenuRepository(menuWithDays)
        val templateRepo = FakeMenuTemplateRepository()
        val viewModel = MenuFormViewModel(menuRepo, Dispatchers.Unconfined, templates = templateRepo)

        val date1 = calendarDay(System.currentTimeMillis(), 1)
        val date2 = calendarDay(System.currentTimeMillis(), 2)
        val date3 = calendarDay(System.currentTimeMillis(), 3)
        val date4 = calendarDay(System.currentTimeMillis(), 4)

        viewModel.openForm(5L)
        viewModel.updateName("Menú Cíclico")
        viewModel.toggleDate(date1)
        viewModel.toggleDate(date2)
        viewModel.toggleDate(date3)
        viewModel.toggleDate(date4)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isEmpty())
        assertEquals(true, savedCalled)
        assertEquals(5L, templateRepo.createdFromTemplateId)
        assertEquals(date1, templateRepo.createdStartDate)
        assertEquals(date4, templateRepo.createdEndDate)
    }

    @Test
    fun toggleDate_whenDateOccupiedByExistingMenu_showsWarning() = runBlocking {
        val date1 = calendarDay(System.currentTimeMillis(), 1)
        val date5 = calendarDay(System.currentTimeMillis(), 5)

        val activeMenu = Menu(id = 10L, name = "Menú Existente", startDate = date1, endDate = date5, isTemplate = false)
        val activeMenuWithDays = MenuWithDays(menu = activeMenu, days = emptyList())

        class FakeMenuRepoWithActive : MenuRepository {
            override suspend fun crearMenu(name: String, startDate: Long, endDate: Long, selectedDaysOfWeek: List<Int>): Long = 1L
            override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(activeMenuWithDays)
            override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(listOf(activeMenu))
            override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
            override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {}
            override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> = MutableStateFlow(emptyList())
            override suspend fun eliminarMenu(menuId: Long) {}
        }

        val viewModel = MenuFormViewModel(FakeMenuRepoWithActive(), Dispatchers.Unconfined)
        val targetDate = calendarDay(System.currentTimeMillis(), 2)
        viewModel.toggleDate(targetDate)

        val warnings = viewModel.uiState.value.warnings
        assertTrue(warnings.isNotEmpty())
        assertTrue(warnings[0].contains("Menú Existente"))
    }
}
