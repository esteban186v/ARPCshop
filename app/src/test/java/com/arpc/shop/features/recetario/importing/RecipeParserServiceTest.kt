package com.arpc.shop.features.recetario.importing

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientCategory
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeWithVariants
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class RecipeParserServiceTest {

    private class FakeRecipeRepository : RecipeRepository {
        override suspend fun createRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>): Long = 10L
        override suspend fun updateRecipe(recipe: Recipe, ingredients: List<Pair<Long, Pair<String, String>>>, steps: List<String>) {}
        override suspend fun deleteRecipe(id: Long) {}
        override suspend fun getRecipeById(id: Long): Recipe? = null
        override suspend fun getRecipeFull(id: Long): RecipeFull? = null
        override fun getAllRecipes(): Flow<List<Recipe>> = MutableStateFlow(emptyList())
        override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> = MutableStateFlow(emptyList())
    }

    private class FakeIngredientRepository : IngredientRepository {
        override suspend fun createIngredient(name: String, categoryId: Long?): Long = 1L
        override suspend fun getByName(name: String): Ingredient? = null
        override suspend fun getById(id: Long): Ingredient? = null
        override fun getAllIngredients(): Flow<List<Ingredient>> = MutableStateFlow(emptyList())
    }

    private val parserService = RecipeParserService(FakeRecipeRepository(), FakeIngredientRepository())

    @Test
    fun parseStream_validTxt_parsesCorrectly() {
        val txtContent = """
            NOMBRE: Milanesa Napolitana
            CATEGORIA: almuerzo
            DIFICULTAD: facil
            TIEMPO: 30

            INGREDIENTES:
            - 500 g Carne
            - 2 Huevos
            - Sal a gusto

            PASOS:
            1. Pasarle huevo a la carne.
            2. Empanar y cocinar al horno.
        """.trimIndent()

        val inputStream = ByteArrayInputStream(txtContent.toByteArray(Charsets.UTF_8))
        val dto = parserService.parseStream(inputStream, "receta.txt")

        assertEquals("Milanesa Napolitana", dto.name)
        assertEquals("almuerzo", dto.category)
        assertEquals("facil", dto.difficulty)
        assertEquals(30, dto.prepTimeMinutes)
        assertEquals(3, dto.ingredients.size)
        assertEquals(2, dto.steps.size)

        assertEquals("500", dto.ingredients[0].quantity)
        assertEquals("g", dto.ingredients[0].unit)
        assertEquals("Carne", dto.ingredients[0].name)

        assertEquals("2", dto.ingredients[1].quantity)
        assertEquals("", dto.ingredients[1].unit)
        assertEquals("Huevos", dto.ingredients[1].name)

        assertEquals("", dto.ingredients[2].quantity)
        assertEquals("", dto.ingredients[2].unit)
        assertEquals("Sal a gusto", dto.ingredients[2].name)
    }

    @Test
    fun parseStream_validDocxZip_parsesCorrectly() {
        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
              <w:body>
                <w:p><w:r><w:t>NOMBRE: Flan Casero</w:t></w:r></w:p>
                <w:p><w:r><w:t>CATEGORIA: postre</w:t></w:r></w:p>
                <w:p><w:r><w:t>DIFICULTAD: facil</w:t></w:r></w:p>
                <w:p><w:r><w:t>TIEMPO: 50</w:t></w:r></w:p>
                <w:p><w:r><w:t>INGREDIENTES:</w:t></w:r></w:p>
                <w:p><w:r><w:t>- 1 l Leche</w:t></w:r></w:p>
                <w:p><w:r><w:t>- 6 Huevos</w:t></w:r></w:p>
                <w:p><w:r><w:t>PASOS:</w:t></w:r></w:p>
                <w:p><w:r><w:t>1. Mezclar todo y hornear a baño maría.</w:t></w:r></w:p>
              </w:body>
            </w:document>""".trimIndent()

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("word/document.xml"))
            zos.write(documentXml.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        val inputStream = ByteArrayInputStream(baos.toByteArray())
        val dto = parserService.parseStream(inputStream, "receta.docx")

        assertEquals("Flan Casero", dto.name)
        assertEquals("postre", dto.category)
        assertEquals("facil", dto.difficulty)
        assertEquals(50, dto.prepTimeMinutes)
        assertEquals(2, dto.ingredients.size)
        assertEquals(1, dto.steps.size)
    }

    @Test
    fun parseStream_missingNombre_throwsRecipeParseException() {
        val txtContent = """
            CATEGORIA: almuerzo
            DIFICULTAD: facil
            TIEMPO: 30

            INGREDIENTES:
            - 1 kg Pollo

            PASOS:
            1. Cocinar.
        """.trimIndent()

        val inputStream = ByteArrayInputStream(txtContent.toByteArray(Charsets.UTF_8))
        val exception = assertThrows(RecipeParseException::class.java) {
            parserService.parseStream(inputStream, "receta.txt")
        }

        assertNotNull(exception.message)
        assertEquals(true, exception.message?.contains("NOMBRE", ignoreCase = true))
    }

    @Test
    fun parseStream_invalidCategoria_throwsRecipeParseException() {
        val txtContent = """
            NOMBRE: Guiso
            CATEGORIA: pizza
            DIFICULTAD: facil
            TIEMPO: 30

            INGREDIENTES:
            - 1 kg Arroz

            PASOS:
            1. Cocinar arroz.
        """.trimIndent()

        val inputStream = ByteArrayInputStream(txtContent.toByteArray(Charsets.UTF_8))
        val exception = assertThrows(RecipeParseException::class.java) {
            parserService.parseStream(inputStream, "receta.txt")
        }

        assertNotNull(exception.message)
        assertEquals(true, exception.message?.contains("Categoría inválida", ignoreCase = true))
    }

    @Test
    fun parseStream_invalidDificultad_throwsRecipeParseException() {
        val txtContent = """
            NOMBRE: Sopa
            CATEGORIA: cena
            DIFICULTAD: extrema
            TIEMPO: 20

            INGREDIENTES:
            - 1 l Agua

            PASOS:
            1. Hervir agua.
        """.trimIndent()

        val inputStream = ByteArrayInputStream(txtContent.toByteArray(Charsets.UTF_8))
        val exception = assertThrows(RecipeParseException::class.java) {
            parserService.parseStream(inputStream, "receta.txt")
        }

        assertNotNull(exception.message)
        assertEquals(true, exception.message?.contains("Dificultad inválida", ignoreCase = true))
    }
}
