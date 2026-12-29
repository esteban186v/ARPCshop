package com.arpc.shop.core.units

import com.arpc.shop.core.database.UnitConversionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnitsTest {

    @Test
    fun sameFamilyConversionsUseFixedUnits() {
        assertEquals(1500.0, Units.convert(1.5, "kg", "g")!!, 0.0001)
        assertEquals(1.5, Units.convert(1500.0, "g", "kg")!!, 0.0001)
        assertEquals(0.5, Units.convert(500.0, "mg", "g")!!, 0.0001)
        assertEquals(750.0, Units.convert(0.75, "l", "ml")!!, 0.0001)
        assertEquals(1.0, Units.convert(1000.0, "ml", "l")!!, 0.0001)
    }

    @Test
    fun aliasesAreNormalisedToFixedUnits() {
        assertEquals("g", Units.normalize("Gramos"))
        assertEquals("kg", Units.normalize(" KILO "))
        assertEquals("ml", Units.normalize("mililitros"))
        assertEquals("l", Units.normalize("litros"))
        assertEquals("unidad", Units.normalize("ud"))
        assertEquals(3.0, Units.convert(3.0, "uds", "unidad")!!, 0.0001)
        assertEquals(24.0, Units.convert(2.0, "docenas", "unidad")!!, 0.0001)
    }

    @Test
    fun differentFamiliesWithoutSpecificConversionReturnNull() {
        assertNull(Units.convert(2.0, "unidad", "g"))
        assertNull(Units.convert(2.0, "taza", "g"))
        assertNull(Units.convert(2.0, "g", "ml"))
    }

    @Test
    fun ingredientSpecificConversionOverridesUniversal() {
        val conversions = listOf(
            UnitConversionEntity(id = 1, fromUnit = "unidad", toUnit = "g", factor = 150.0, ingredientId = 42L)
        )
        assertEquals(300.0, Units.convert(2.0, "unidad", "g", conversions, 42L)!!, 0.0001)
        assertNull(Units.convert(2.0, "unidad", "g", conversions, 43L))
    }

    @Test
    fun specificConversionWinsOverBuiltInFactor() {
        val conversions = listOf(
            UnitConversionEntity(id = 1, fromUnit = "kg", toUnit = "g", factor = 900.0, ingredientId = 7L)
        )
        assertEquals(900.0, Units.convert(1.0, "kg", "g", conversions, 7L)!!, 0.0001)
        assertEquals(1000.0, Units.convert(1.0, "kg", "g", conversions, 8L)!!, 0.0001)
    }

    @Test
    fun reverseSpecificConversionIsSupported() {
        val conversions = listOf(
            UnitConversionEntity(id = 1, fromUnit = "unidad", toUnit = "g", factor = 150.0, ingredientId = 42L)
        )
        assertEquals(2.0, Units.convert(300.0, "g", "unidad", conversions, 42L)!!, 0.0001)
    }

    @Test
    fun universalTableConversionIsUsedAsFallbackForUnknownUnits() {
        val conversions = listOf(
            UnitConversionEntity(id = 1, fromUnit = "taza", toUnit = "g", factor = 250.0, ingredientId = null)
        )
        assertEquals(500.0, Units.convert(2.0, "taza", "g", conversions)!!, 0.0001)
    }

    @Test
    fun fixedBaseForResolvesFamilyBase() {
        assertEquals("g", Units.fixedBaseFor("kg"))
        assertEquals("g", Units.fixedBaseFor("g"))
        assertEquals("ml", Units.fixedBaseFor("l"))
        assertEquals("unidad", Units.fixedBaseFor("ud"))
        assertEquals("unidad", Units.fixedBaseFor(null))
        assertEquals("taza", Units.fixedBaseFor("taza"))
    }
}
