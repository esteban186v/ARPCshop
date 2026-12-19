package com.arpc.shop.features.planificador

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.database.MenuMealWithPreparation
import com.arpc.shop.core.repository.MenuRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuFormViewModelTest {

    private class FakeMenuRepository : MenuRepository {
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

        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(null)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {}
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<MenuMealWithPreparation>> = MutableStateFlow(emptyList())
        override suspend fun eliminarMenu(menuId: Long) {}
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
}
