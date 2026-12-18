package com.arpc.shop.core.repository

import com.arpc.shop.core.database.AppDatabase
import com.arpc.shop.core.database.IngredientCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientCategoryRepositoryTest {

    @Test
    fun defaultCategories_containsExpectedItems() {
        val defaults = AppDatabase.DEFAULT_CATEGORIES
        assertEquals(8, defaults.size)
        assertTrue(defaults.contains("Lácteos"))
        assertTrue(defaults.contains("Verduras"))
        assertTrue(defaults.contains("Frutas"))
        assertTrue(defaults.contains("Carnes"))
        assertTrue(defaults.contains("Pescados"))
        assertTrue(defaults.contains("Granos"))
        assertTrue(defaults.contains("Especias"))
        assertTrue(defaults.contains("Otros"))
    }

    @Test
    fun createCategoryModel_setsNameCorrectly() {
        val cat = IngredientCategory(id = 5L, name = "Bebidas")
        assertEquals(5L, cat.id)
        assertEquals("Bebidas", cat.name)
    }
}
