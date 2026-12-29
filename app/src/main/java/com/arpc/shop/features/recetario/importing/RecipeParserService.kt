package com.arpc.shop.features.recetario.importing

import android.content.Context
import android.net.Uri
import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.RecipeRepository
import java.io.InputStream
import java.util.zip.ZipInputStream

data class ParsedIngredientDTO(
    val quantity: String,
    val unit: String,
    val name: String
)

data class RecipeDTO(
    val name: String,
    val category: String,
    val difficulty: String,
    val prepTimeMinutes: Int,
    val ingredients: List<ParsedIngredientDTO>,
    val steps: List<String>
)

class RecipeParseException(message: String, cause: Throwable? = null) : Exception(message, cause)

class RecipeParserService(
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository
) {

    private val validCategories = setOf("desayuno", "merienda", "postre", "bebida", "almuerzo", "cena")
    private val validDifficulties = setOf("facil", "medio", "dificil")

    suspend fun importAndSave(context: Context, uri: Uri, fileName: String): Result<Pair<Long, RecipeDTO>> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(RecipeParseException("No se pudo abrir el archivo seleccionado."))

            val dto = parseStream(inputStream, fileName)

            // Save to Room Database
            val savedIngredientPairs = dto.ingredients.map { ingDto ->
                val ingredientId = ingredientRepository.createIngredient(ingDto.name)
                ingredientRepository.ensureCanonicalUnit(ingredientId, ingDto.unit)
                Pair(ingredientId, Pair(ingDto.quantity, ingDto.unit))
            }

            val recipe = Recipe(
                name = dto.name,
                category = dto.category,
                difficulty = dto.difficulty,
                prepTimeMinutes = dto.prepTimeMinutes
            )

            val recipeId = recipeRepository.createRecipe(recipe, savedIngredientPairs, dto.steps)
            Result.success(Pair(recipeId, dto))
        } catch (e: Exception) {
            Result.failure(if (e is RecipeParseException) e else RecipeParseException(e.message ?: "Error en la importación", e))
        }
    }

    fun parseStream(inputStream: InputStream, fileName: String): RecipeDTO {
        val text = if (fileName.endsWith(".docx", ignoreCase = true) || isZipStream(inputStream)) {
            extractTextFromDocxStream(inputStream)
        } else {
            inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }

        return parseTextContent(text)
    }

    private fun isZipStream(inputStream: InputStream): Boolean {
        if (!inputStream.markSupported()) return false
        inputStream.mark(4)
        val b = ByteArray(4)
        val read = inputStream.read(b)
        inputStream.reset()
        return read == 4 && b[0] == 0x50.toByte() && b[1] == 0x4B.toByte() && b[2] == 0x03.toByte() && b[3] == 0x04.toByte()
    }

    private fun extractTextFromDocxStream(inputStream: InputStream): String {
        val zipStream = ZipInputStream(inputStream)
        var documentXmlText: String? = null

        try {
            var entry = zipStream.nextEntry
            while (entry != null) {
                if (entry.name.equals("word/document.xml", ignoreCase = true)) {
                    documentXmlText = zipStream.bufferedReader(Charsets.UTF_8).readText()
                    break
                }
                zipStream.closeEntry()
                entry = zipStream.nextEntry
            }
        } catch (e: Exception) {
            throw RecipeParseException("El archivo no es un documento Word .docx válido.", e)
        } finally {
            try { zipStream.close() } catch (_: Exception) {}
        }

        if (documentXmlText == null) {
            throw RecipeParseException("El archivo no contiene la estructura word/document.xml requerida.")
        }

        return parseDocumentXmlText(documentXmlText)
    }

    private fun parseDocumentXmlText(xmlContent: String): String {
        val paragraphRegex = Regex("<w:p\\b[^>]*>(.*?)</w:p>", RegexOption.DOT_MATCHES_ALL)
        val textRegex = Regex("<w:t\\b[^>]*>(.*?)</w:t>", RegexOption.DOT_MATCHES_ALL)

        val paragraphs = mutableListOf<String>()
        for (pMatch in paragraphRegex.findAll(xmlContent)) {
            val pContent = pMatch.groupValues[1]
            val sb = StringBuilder()
            for (tMatch in textRegex.findAll(pContent)) {
                val tText = tMatch.groupValues[1]
                    .replace("&lt;", "<")
                    .replace("&gt;", ">")
                    .replace("&quot;", "\"")
                    .replace("&apos;", "'")
                    .replace("&amp;", "&")
                sb.append(tText)
            }
            val text = sb.toString().trim()
            if (text.isNotEmpty()) {
                paragraphs.add(text)
            }
        }
        return paragraphs.joinToString("\n")
    }

    fun parseTextContent(text: String): RecipeDTO {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }

        var name: String? = null
        var category: String? = null
        var difficulty: String? = null
        var prepTime: Int? = null

        val ingredients = mutableListOf<ParsedIngredientDTO>()
        val steps = mutableListOf<String>()

        var currentSection = Section.HEADER

        for (line in lines) {
            when {
                line.startsWith("NOMBRE:", ignoreCase = true) -> {
                    name = line.substringAfter(":").trim()
                }
                line.startsWith("CATEGORIA:", ignoreCase = true) -> {
                    category = line.substringAfter(":").trim().lowercase()
                }
                line.startsWith("DIFICULTAD:", ignoreCase = true) -> {
                    difficulty = line.substringAfter(":").trim().lowercase()
                }
                line.startsWith("TIEMPO:", ignoreCase = true) -> {
                    prepTime = line.substringAfter(":").trim().toIntOrNull()
                }
                line.equals("INGREDIENTES:", ignoreCase = true) -> {
                    currentSection = Section.INGREDIENTS
                }
                line.equals("PASOS:", ignoreCase = true) -> {
                    currentSection = Section.STEPS
                }
                else -> {
                    when (currentSection) {
                        Section.INGREDIENTS -> {
                            if (line.startsWith("-")) {
                                val ingredientText = line.removePrefix("-").trim()
                                if (ingredientText.isNotEmpty()) {
                                    ingredients.add(parseIngredientLine(ingredientText))
                                }
                            }
                        }
                        Section.STEPS -> {
                            val stepText = line.replaceFirst(Regex("^\\d+\\.\\s*"), "").trim()
                            if (stepText.isNotEmpty()) {
                                steps.add(stepText)
                            }
                        }
                        Section.HEADER -> {}
                    }
                }
            }
        }

        if (name.isNullOrEmpty()) {
            throw RecipeParseException("Falta el campo obligatorio NOMBRE:")
        }
        if (category == null || !validCategories.contains(category)) {
            throw RecipeParseException("Categoría inválida '$category'. Debe ser una de: $validCategories")
        }
        if (difficulty == null || !validDifficulties.contains(difficulty)) {
            throw RecipeParseException("Dificultad inválida '$difficulty'. Debe ser una de: $validDifficulties")
        }
        if (prepTime == null || prepTime <= 0) {
            throw RecipeParseException("Tiempo de preparación inválido. Debe ser un número entero mayor a 0")
        }
        if (ingredients.isEmpty()) {
            throw RecipeParseException("La receta debe incluir al menos 1 ingrediente en la sección INGREDIENTES:")
        }
        if (steps.isEmpty()) {
            throw RecipeParseException("La receta debe incluir al menos 1 paso en la sección PASOS:")
        }

        return RecipeDTO(
            name = name,
            category = category,
            difficulty = difficulty,
            prepTimeMinutes = prepTime,
            ingredients = ingredients,
            steps = steps
        )
    }

    private enum class Section { HEADER, INGREDIENTS, STEPS }

    private fun parseIngredientLine(text: String): ParsedIngredientDTO {
        val parts = text.split("\\s+".toRegex())
        if (parts.isEmpty()) return ParsedIngredientDTO("", "", text)

        val firstToken = parts[0]
        val isNumber = firstToken.matches(Regex("^\\d+([.,]\\d+)?$"))

        return if (isNumber) {
            if (parts.size >= 3) {
                val quantity = firstToken
                val unit = parts[1]
                val name = parts.drop(2).joinToString(" ")
                ParsedIngredientDTO(quantity, unit, name)
            } else if (parts.size == 2) {
                val quantity = firstToken
                val name = parts[1]
                ParsedIngredientDTO(quantity, "", name)
            } else {
                ParsedIngredientDTO(firstToken, "", "")
            }
        } else {
            ParsedIngredientDTO("", "", text)
        }
    }
}
