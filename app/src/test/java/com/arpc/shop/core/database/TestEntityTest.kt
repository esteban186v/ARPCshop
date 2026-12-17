package com.arpc.shop.core.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TestEntityTest {

    @Test
    fun createTestEntity_defaultValuesSetCorrectly() {
        val beforeTime = System.currentTimeMillis()
        val entity = TestEntity(name = "Arroz")
        val afterTime = System.currentTimeMillis()

        assertEquals("Arroz", entity.name)
        assertEquals(0L, entity.id)
        assertTrue(entity.createdAt in beforeTime..afterTime)
    }

    @Test
    fun createTestEntity_customIdAndTimestamp() {
        val entity = TestEntity(id = 42L, name = "Leche", createdAt = 1000L)
        assertEquals(42L, entity.id)
        assertEquals("Leche", entity.name)
        assertEquals(1000L, entity.createdAt)
    }
}
