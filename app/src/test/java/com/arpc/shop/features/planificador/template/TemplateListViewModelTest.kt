package com.arpc.shop.features.planificador.template

import com.arpc.shop.core.database.Menu
import com.arpc.shop.core.database.MenuDay
import com.arpc.shop.core.database.MenuDayWithMeals
import com.arpc.shop.core.database.MenuWithDays
import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.MenuTemplateRepository
import com.arpc.shop.features.planificador.MenuFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateListViewModelTest {

    private class FakeMenuTemplateRepository(
        private val templatesList: List<Menu>
    ) : MenuTemplateRepository {
        var createdFromTemplateId: Long? = null
        override suspend fun guardarComoPlantilla(menuId: Long, templateName: String): Long = 1L
        override fun listarPlantillas(): Flow<List<Menu>> = MutableStateFlow(templatesList.filter { it.isTemplate })
        override suspend fun crearMenuDesdePlantilla(templateId: Long, newStartDate: Long, newEndDate: Long, selectedDaysOfWeek: List<Int>, newName: String?): Long {
            createdFromTemplateId = templateId
            return 1L
        }
        override suspend fun crearMenuDesdePlantillaEnFechas(templateId: Long, dateToTemplateDayIndex: List<Pair<Long, Int>>, newName: String): Long {
            createdFromTemplateId = templateId
            return 1L
        }
    }

    private class FakeMenuRepository(val data: MenuWithDays? = null) : MenuRepository {
        var deletedId: Long? = null
        override suspend fun crearMenu(name: String, startDate: Long, endDate: Long, selectedDaysOfWeek: List<Int>): Long = 1L
        override fun obtenerMenuConDias(menuId: Long): Flow<MenuWithDays?> = MutableStateFlow(data)
        override fun obtenerTodosLosMenus(): Flow<List<Menu>> = MutableStateFlow(emptyList())
        override suspend fun asignarRecetaAComida(menuMealId: Long, recipeId: Long?) {}
        override suspend fun confirmarPreparacion(menuMealId: Long, confirmed: Boolean) {}
        override fun obtenerPreparacionesDelDia(today: Long): Flow<List<com.arpc.shop.core.database.MenuMealWithPreparation>> = MutableStateFlow(emptyList())
        override suspend fun eliminarMenu(menuId: Long) {
            deletedId = menuId
        }
    }

    @Test
    fun emptyTemplateWarnsAndCanBeCopied() = runBlocking {
        val template = Menu(id = 7L, name = "Base", isTemplate = true)
        val day1 = MenuDay(id = 1L, menuId = 7L, date = 0L, dayOfWeek = 1)
        val dayWithMeals = MenuDayWithMeals(day = day1, meals = emptyList())
        val templateWithDays = MenuWithDays(menu = template, days = listOf(dayWithMeals))

        val repo = FakeMenuTemplateRepository(listOf(template))
        val form = MenuFormViewModel(FakeMenuRepository(templateWithDays), Dispatchers.Unconfined, repo)
        form.openForm(7L)
        assertEquals("Base", form.uiState.value.source)
        assertEquals(true, form.uiState.value.incomplete)
        assertEquals(1, form.uiState.value.templateDayCount)
        form.updateName("Nuevo")
        var saved = false
        form.saveMenu { saved = true }
        assertEquals(true, saved)
        assertEquals(7L, repo.createdFromTemplateId)
    }

    @Test
    fun deletedTemplateBlocksSave() = runBlocking {
        val form = MenuFormViewModel(FakeMenuRepository(), Dispatchers.Unconfined)
        form.openForm(7L)
        assertTrue(form.uiState.value.errors.isNotEmpty())
        form.updateName("Nuevo")
        var saved = false
        form.saveMenu { saved = true }
        assertEquals(false, saved)
    }

    @Test
    fun listarPlantillas_exposesOnlyTemplates() = runBlocking {
        val menus = listOf(
            Menu(id = 1L, name = "Template 1", isTemplate = true),
            Menu(id = 2L, name = "Regular Menu", isTemplate = false)
        )
        val templateRepo = FakeMenuTemplateRepository(menus)
        val menuRepo = FakeMenuRepository()
        val viewModel = TemplateListViewModel(templateRepo, menuRepo, Dispatchers.Unconfined)

        val list = viewModel.templates.value
        assertEquals(1, list.size)
        assertEquals("Template 1", list[0].name)
    }

    @Test
    fun deleteTemplate_invokesRepositoryDelete() = runBlocking {
        val templateRepo = FakeMenuTemplateRepository(emptyList())
        val menuRepo = FakeMenuRepository()
        val viewModel = TemplateListViewModel(templateRepo, menuRepo, Dispatchers.Unconfined)

        viewModel.deleteTemplate(99L)

        assertEquals(99L, menuRepo.deletedId)
    }

    @Test
    fun listarPlantillas_emptyListReturnsEmpty() = runBlocking {
        val templateRepo = FakeMenuTemplateRepository(emptyList())
        val menuRepo = FakeMenuRepository()
        val viewModel = TemplateListViewModel(templateRepo, menuRepo, Dispatchers.Unconfined)

        val list = viewModel.templates.value
        assertEquals(0, list.size)
    }
}
