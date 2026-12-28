package com.arpc.shop.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuantityFormatTest {

    @Test fun gramsBelowThousandKeepGrams() {
        assertEquals("500" + UNIT_GAP + "g", formatQuantity(500.0, "g"))
    }

    @Test fun gramsAtThousandScaleToKilograms() {
        assertEquals("1" + UNIT_GAP + "kg", formatQuantity(1000.0, "g"))
    }

    @Test fun gramsAboveThousandScaleWithCommaDecimal() {
        assertEquals("1,2" + UNIT_GAP + "kg", formatQuantity(1200.0, "g"))
    }

    @Test fun millilitresScaleToLitres() {
        assertEquals("1,5" + UNIT_GAP + "l", formatQuantity(1500.0, "ml"))
    }

    @Test fun millilitresBelowThousandStayMillilitres() {
        assertEquals("250" + UNIT_GAP + "ml", formatQuantity(250.0, "ml"))
    }

    @Test fun countsNeverScaleAndKeepUnit() {
        assertEquals("3" + UNIT_GAP + "ud", formatQuantity(3.0, "ud"))
        assertEquals("12" + UNIT_GAP + "ud", formatQuantity(12.0, "ud"))
    }

    @Test fun unknownUnitIsPreservedNotDropped() {
        assertEquals("2" + UNIT_GAP + "cucharadas", formatQuantity(2.0, "cucharadas"))
    }

    @Test fun zeroKeepsItsUnit() {
        assertEquals("0" + UNIT_GAP + "g", formatQuantity(0.0, "g"))
    }

    @Test fun nullAndNonFiniteRenderDashNeverBareNumber() {
        assertEquals("—", formatQuantity(null, "g"))
        assertEquals("—", formatQuantity(Double.NaN, "g"))
        assertEquals("—", formatQuantity(Double.POSITIVE_INFINITY, "g"))
        assertEquals("—", formatQuantity(-5.0, "g"))
    }

    @Test fun unitIsGluedWithNonBreakingSpace() {
        val out = formatQuantity(1200.0, "g")
        assertTrue(out.contains(UNIT_GAP))
        assertTrue(out.endsWith("kg"))
    }

    @Test fun legacyStringQuantityIsParsedWithComma() {
        assertEquals("1,5" + UNIT_GAP + "kg", formatLegacyQuantity("1500", "g"))
        assertEquals("1,5" + UNIT_GAP + "l", formatLegacyQuantity("1,5", "l"))
        assertEquals("—", formatLegacyQuantity("abc", "g"))
        assertEquals("—", formatLegacyQuantity(null, "g"))
    }

    @Test fun unitPriceCarriesCurrencyPerCanonicalUnit() {
        assertEquals("0,0020" + UNIT_GAP + "€/g", formatUnitPrice(0.002, "g"))
        assertEquals("—", formatUnitPrice(null, "g"))
        assertEquals("—", formatUnitPrice(0.0, "g"))
    }

    @Test fun moneyUsesSpanishFormat() {
        assertEquals("1,49" + UNIT_GAP + "€", formatMoney(1.49))
        assertEquals("—", formatMoney(null))
    }
}
