package com.arpc.shop.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun testKey_hasCorrectName() {
        assertEquals("test_key", UserPreferences.TEST_KEY.name)
    }
}
