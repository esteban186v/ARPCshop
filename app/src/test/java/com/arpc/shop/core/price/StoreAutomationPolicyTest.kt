package com.arpc.shop.core.price

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreAutomationPolicyTest {

    @Test
    fun isAutomatable_returnsTrueOnlyForHiperDinoUrlsWithoutQueryParameters() {
        assertTrue(isAutomatable("https://www.hiperdino.es/c9499/cebolla-butty-1-kg.html"))
        assertTrue(isAutomatable("http://hiperdino.es/producto/123"))
    }

    @Test
    fun isAutomatable_returnsFalseForUrlsWithQueryParameters() {
        assertFalse(isAutomatable("https://www.hiperdino.es/c9499/cebolla-butty-1-kg.html?promo=123"))
        assertFalse(isAutomatable("https://hiperdino.es/producto/123?sort=asc"))
    }

    @Test
    fun isAutomatable_returnsFalseForMercadonaAndAldiAndOtherDomains() {
        assertFalse(isAutomatable("https://tienda.mercadona.es/product/69089/cebollas-malla"))
        assertFalse(isAutomatable("https://www.aldi.es/can/producto/cebolla-509700999.html"))
        assertFalse(isAutomatable("https://www.carrefour.es/supermercado"))
        assertFalse(isAutomatable("invalid-url"))
    }
}
