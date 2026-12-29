package com.arpc.shop.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuantityFormatTest {

    @Test fun ac1_gramsBelowThousandKeepGrams() {
        assertEquals("500" + UNIT_GAP + "g", fmtQty(500.0, "g"))
    }

    @Test fun ac2_gramsAtOrAboveThousandScaleToKilogramsWithSpanishComma() {
        assertEquals("1,2" + UNIT_GAP + "kg", fmtQty(1200.0, "g"))
    }

    @Test fun ac3_millilitresAboveThousandScaleToLitres() {
        assertEquals("1,5" + UNIT_GAP + "l", fmtQty(1500.0, "ml"))
    }

    @Test fun ac4_countsNeverScaleAndKeepUnit() {
        assertEquals("3" + UNIT_GAP + "ud", fmtQty(3.0, "ud"))
    }

    @Test fun ac5_millilitresBelowThousandStayMillilitres() {
        assertEquals("750" + UNIT_GAP + "ml", fmtQty(750.0, "ml"))
    }

    @Test fun ac6_nullOrEmptyUnitOutputsSinUnidadNeverBareNumber() {
        assertEquals("3" + UNIT_GAP + "(sin unidad)", fmtQty(3.0, null))
        assertEquals("3" + UNIT_GAP + "(sin unidad)", fmtQty(3.0, ""))
    }

    @Test fun ac7_nullAmountOutputsDash() {
        assertEquals("—", fmtQty(null, "g"))
    }

    @Test fun ac8_unitPriceCarriesCurrencyPerCanonicalUnit() {
        assertEquals("0,0020" + UNIT_GAP + "€/g", fmtUnitPrice(0.002, "g"))
    }

    @Test fun ac9_unitPriceWithoutUnitOutputsUnidadDesconocida() {
        assertEquals("0,0020" + UNIT_GAP + "€ (sin unidad de referencia)", fmtUnitPrice(0.002, null))
        assertEquals("0,0020" + UNIT_GAP + "€ (sin unidad de referencia)", fmtUnitPrice(0.002, ""))
    }

    @Test fun ac10_formatPackageIdenticalToFormatQuantity() {
        assertEquals("1" + UNIT_GAP + "kg", fmtPack(1.0, "kg"))
    }

    @Test fun ac11_decimalSeparatorIsCommaNotDot() {
        val out = fmtQty(1.5, "kg")
        assertTrue(out.contains(","))
        assertTrue(!out.contains("."))
    }

    @Test fun ac12_nanOutputsDashAndZeroKeepsUnit() {
        assertEquals("—", fmtQty(Double.NaN, "g"))
        assertEquals("0" + UNIT_GAP + "g", fmtQty(0.0, "g"))
    }

    @Test fun ac13_legacyStringQuantityIsParsedWithCommaOrDot() {
        assertEquals("1,5" + UNIT_GAP + "l", fmtQtyText("1,5", "l"))
        assertEquals("1,5" + UNIT_GAP + "kg", fmtQtyText("1500", "g"))
        assertEquals("—", fmtQtyText("invalid", "g"))
    }

    @Test fun moneyUsesSpanishFormat() {
        assertEquals("1,49" + UNIT_GAP + "€", fmtMoney(1.49))
        assertEquals("1,49" + UNIT_GAP + "USD", fmtMoney(1.49, "USD"))
        assertEquals("—", fmtMoney(null))
    }

    @Test fun fmtQty_negativeAmountKeepsSignAndUnit() {
        assertEquals("-200" + UNIT_GAP + "g", fmtQty(-200.0, "g"))
        assertEquals("-1,2" + UNIT_GAP + "kg", fmtQty(-1200.0, "g"))
    }

    @Test fun fmtUnitPrice_unknownUnitIsNotRenderedAsUnitName() {
        val out = fmtUnitPrice(0.002, null)
        assertTrue(out.contains("(sin unidad de referencia)"))
        assertFalse(out.contains("€/unidad"))
    }
}
