package com.arpc.shop.features.planificador

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.MenuTemplateRepository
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
        viewModel.updateStartDate(1000L)
        viewModel.updateEndDate(500L)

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
        viewModel.updateStartDate(1000L)
        viewModel.updateEndDate(2000L)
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

        viewModel.updateName("Menú Semanal")
        viewModel.updateStartDate(1000L)
        viewModel.updateEndDate(5000L)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isEmpty())
        assertEquals(true, savedCalled)
        assertEquals("Menú Semanal", repo.createdMenuName)
        assertEquals(1000L, repo.createdStartDate)
        assertEquals(5000L, repo.createdEndDate)
    }

    @Test
    fun openForm_templateMode_preloadsTemplateSource() = runBlocking {
        val menu = Menu(id = 5L, name = "Plantilla Verano", isTemplate = true)
        val menuWithDays = MenuWithDays(menu = menu, days = emptyList())
        val menuRepo = FakeMenuRepository(menuWithDays)
        val templateRepo = FakeMenuTemplateRepository()
        val viewModel = MenuFormViewModel(menuRepo, Dispatchers.Unconfined, templates = templateRepo)

        viewModel.openForm(5L)

        val state = viewModel.uiState.value
        assertEquals("Plantilla Verano", state.source)
        assertEquals(5L, state.templateId)
    }

    @Test
    fun saveMenu_templateMode_invokesCrearMenuDesdePlantilla() = runBlocking {
        val menu = Menu(id = 5L, name = "Plantilla Verano", isTemplate = true)
        val menuWithDays = MenuWithDays(menu = menu, days = emptyList())
        val menuRepo = FakeMenuRepository(menuWithDays)
        val templateRepo = FakeMenuTemplateRepository()
        val viewModel = MenuFormViewModel(menuRepo, Dispatchers.Unconfined, templates = templateRepo)

        viewModel.openForm(5L)
        viewModel.updateName("Nuevo Menú Verano")
        viewModel.updateStartDate(1000L)
        viewModel.updateEndDate(5000L)

        var savedCalled = false
        viewModel.saveMenu { savedCalled = true }

        val state = viewModel.uiState.value
        assertTrue(state.errors.isEmpty())
        assertEquals(true, savedCalled)
        assertEquals(5L, templateRepo.createdFromTemplateId)
        assertEquals("Nuevo Menú Verano", templateRepo.createdName)
        assertEquals(1000L, templateRepo.createdStartDate)
        assertEquals(5000L, templateRepo.createdEndDate)
    }
}
