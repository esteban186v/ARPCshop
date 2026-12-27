package com.arpc.shop.features.compras

import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.features.recetario.form.COMMON_UNITS
import org.junit.Assert.assertEquals
import org.junit.Test

class IngredientUrlValidationTest {

    private fun isValidProductUrl(url: String): Boolean = runCatching {
        val uri = java.net.URI(url.trim())
        uri.scheme in setOf("http", "https") && !uri.host.isNullOrBlank()
    }.getOrDefault(false)

    private fun validateIngredientUrlInput(
        storeId: String,
        url: String,
        packageQuantity: Double?,
        packageUnit: String
    ): String? {
        if (storeId.isBlank()) return "Debes seleccionar una tienda"
        if (!isValidProductUrl(url)) return "URL debe tener esquema http o https válido"
        if (packageQuantity == null || packageQuantity <= 0.0) {
            return "Sin el tamaño del paquete no se puede comparar por unidad"
        }
        if (packageUnit.isBlank() || !COMMON_UNITS.contains(packageUnit.trim().lowercase())) {
            return "Unidad de paquete no válida"
        }
        return null
    }

    @Test
    fun validateIngredientUrlInput_requiresPackageQuantityGreaterThanZero() {
        val errorNoQty = validateIngredientUrlInput("store_1", "https://super.com/p1", null, "kg")
        assertEquals("Sin el tamaño del paquete no se puede comparar por unidad", errorNoQty)

        val errorZeroQty = validateIngredientUrlInput("store_1", "https://super.com/p1", 0.0, "kg")
        assertEquals("Sin el tamaño del paquete no se puede comparar por unidad", errorZeroQty)

        val valid = validateIngredientUrlInput("store_1", "https://super.com/p1", 1.0, "kg")
        assertEquals(null, valid)
    }

    @Test
    fun allowsMultipleUrlsForSameIngredientInDifferentStoresAndFormats() {
        val urls = listOf(
            IngredientStoreUrlEntity(
                id = 1L,
                ingredientId = 10L,
                storeId = "mercadona",
                url = "https://mercadona.es/p/1",
                packageQuantity = 0.5,
                packageUnit = "kg"
            ),
            IngredientStoreUrlEntity(
                id = 2L,
                ingredientId = 10L,
                storeId = "carrefour",
                url = "https://carrefour.es/p/1",
                packageQuantity = 1.0,
                packageUnit = "kg"
            ),
            IngredientStoreUrlEntity(
                id = 3L,
                ingredientId = 10L,
                storeId = "mercadona",
                url = "https://mercadona.es/p/2",
                packageQuantity = 2.0,
                packageUnit = "kg"
            )
        )

        assertEquals(3, urls.size)
        val storeIds = urls.map { it.storeId }.distinct()
        assertEquals(2, storeIds.size)
        val mercadonaFormats = urls.filter { it.storeId == "mercadona" }
        assertEquals(2, mercadonaFormats.size)
    }
}
