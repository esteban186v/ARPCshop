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
import org.junit.Assert.assertNull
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
        var createdEnFechasMapping: List<Pair<Long, Int>>? = null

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

        override suspend fun crearMenuDesdePlantillaEnFechas(
            templateId: Long,
            dateToTemplateDayIndex: List<Pair<Long, Int>>,
            newName: String
        ): Long {
            createdFromTemplateId = templateId
            createdEnFechasMapping = dateToTemplateDayIndex
            createdName = newName
            return 20L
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
    fun saveMenu_withoutExplicitDates_usesLegacyCrearMenuDesdePlantilla() = runBlocking {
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
        assertNull(templateRepo.createdEnFechasMapping)
    }

    @Test
    fun saveMenu_with4NonContiguousExplicitDates_invokesCrearMenuDesdePlantillaEnFechasWithExact4DatesAndCyclicIndices() = runBlocking {
        // 3-day template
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

        // 4 non-contiguous dates: Day 1, Day 3, Day 7, Day 10
        val d1 = calendarDay(System.currentTimeMillis(), 1)
        val d3 = calendarDay(System.currentTimeMillis(), 3)
        val d7 = calendarDay(System.currentTimeMillis(), 7)
        val d10 = calendarDay(System.currentTimeMillis(), 10)

        viewModel.openForm(5L)
        viewModel.updateName("Menú 4 Días No Contiguos")
        viewModel.toggleDate(d1)
        viewModel.toggleDate(d3)
        viewModel.toggleDate(d7)
        viewModel.toggleDate(d10)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isEmpty())
        assertEquals(true, savedCalled)

        val mapping = requireNotNull(templateRepo.createdEnFechasMapping)

        // AC-1 & AC-3: Exactly 4 dates created, no unselected intermediate dates (Day 2, 4, 5, 6, 8, 9)
        assertEquals(4, mapping.size)
        val createdDates = mapping.map { it.first }
        assertEquals(listOf(d1, d3, d7, d10), createdDates)

        // AC-2: Cyclic indices order 0, 1, 2, 0
        val createdIndices = mapping.map { it.second }
        assertEquals(listOf(0, 1, 2, 0), createdIndices)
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
