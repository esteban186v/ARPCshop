package com.arpc.shop

import android.net.Uri
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.arpc.shop.core.database.AppDatabase
import com.arpc.shop.core.repository.*
import com.arpc.shop.features.recetario.importing.RecipeParserService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineTest {
    @Test fun importEditPlanCopyAndReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "offline-test.db"
        val file = java.io.File.createTempFile("receta", ".txt", context.cacheDir)
        fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
        context.deleteDatabase(name)
        var db = open()
        try {
            file.writeText("""
                NOMBRE: Pan
                CATEGORIA: cena
                DIFICULTAD: facil
                TIEMPO: 30
                INGREDIENTES:
                - 500 g Harina
                PASOS:
                1. Hornear
            """.trimIndent())
            val parser = RecipeParserService(
                RecipeRepositoryImpl(db.recipeDao(), db.recipeIngredientDao(), db.recipeStepDao()),
                IngredientRepositoryImpl(db.ingredientDao())
            )
            val id = parser.importAndSave(context, Uri.fromFile(file), file.name).getOrThrow().first
            val recipe = requireNotNull(db.recipeDao().getById(id))
            db.recipeDao().update(recipe.copy(name = "Pan integral"))
            val menus = MenuRepositoryImpl(db.menuDao(), db.menuDayDao(), db.menuMealDao(), db.preparationDao())
            val templates = MenuTemplateRepositoryImpl(db.menuDao(), db.menuDayDao(), db.menuMealDao(), db)
            val date = System.currentTimeMillis()
            val menu = menus.crearMenu("Hoy", date, date, emptyList())
            val day = requireNotNull(menus.obtenerMenuConDias(menu).first()).days.single()
            val meal = day.meals.first().meal.id
            menus.asignarRecetaAComida(meal, id)
            menus.confirmarPreparacion(meal, true)
            val copy = withTimeout(20000) {
                val template = templates.guardarComoPlantilla(menu, "Base")
                templates.crearMenuDesdePlantilla(template, date, date, emptyList(), "Copia")
            }
            db.close()
            db = open()
            val saved = requireNotNull(db.menuDao().getMenuWithDays(copy).first())
            assertEquals("Copia", saved.menu.name)
            assertEquals("Pan integral", saved.days.single().meals.mapNotNull { it.recipe }.single().name)
            assertEquals(true, db.preparationDao().observeMenu(menu).first().single().confirmed)
            assertEquals(0, db.preparationDao().observeMenu(copy).first().size)
        } finally {
            db.close()
            context.deleteDatabase(name)
            file.delete()
        }
    }
}
