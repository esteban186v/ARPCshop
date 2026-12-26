package com.arpc.shop.core.price

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PriceExtractorTest {

    @Test
    fun extractPrice_extractsAmountAndCurrencyFromMetaTags() {
        val html = """
            <html>
            <head>
                <meta property="product:price:amount" content="1.49"/>
                <meta property="product:price:currency" content="EUR"/>
            </head>
            <body></body>
            </html>
        """.trimIndent()

        val reading = extractPrice(html)
        assertEquals(1.49, reading!!.price, 0.001)
        assertEquals("EUR", reading.currency)
    }

    @Test
    fun extractPrice_usesProductDataFallbackWhenMetaIsMissing() {
        val html = """
            <script>
                var productData = { "id": "9499", "name": "Cebolla", "price": 1.79 };
            </script>
        """.trimIndent()

        val reading = extractPrice(html)
        assertEquals(1.79, reading!!.price, 0.001)
    }

    @Test
    fun extractPrice_returnsNullWhenHtmlContainsNoPriceData() {
        val html = "<noscript> You need to enable JavaScript to run this app. </noscript>"
        val reading = extractPrice(html)
        assertNull(reading)
    }

    @Test
    fun extractPrice_ignoresVisibleTextPriceAndBeforePrice() {
        val html = """
            <html>
            <head>
                <meta property="product:price:amount" content="1.49"/>
            </head>
            <body>
                <span class="old-price">Antes 2.99€</span>
                <span class="price">1,49€</span>
            </body>
            </html>
        """.trimIndent()

        val reading = extractPrice(html)
        assertEquals(1.49, reading!!.price, 0.001)
    }

    @Test
    fun extractPrice_extractsPackageHintFromItemVariant() {
        val html = """
            <script>
                var productData = { "item_variant": "1 kg" };
            </script>
            <meta property="product:price:amount" content="1.49"/>
        """.trimIndent()

        val reading = extractPrice(html)
        assertEquals("1.49", reading!!.price.toString())
        assertEquals("1 kg", reading.packageHint)
    }
}
