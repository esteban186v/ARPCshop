package com.arpc.shop.core.di

import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.dsl.koinApplication

class KoinModulesTest {

    @Test
    fun databaseModule_isDefined() {
        assertNotNull(databaseModule)
    }

    @Test
    fun dataStoreModule_isDefined() {
        assertNotNull(dataStoreModule)
    }

    @Test
    fun repositoryModule_isDefined() {
        assertNotNull(repositoryModule)
    }

    @Test
    fun coreModule_initializesSuccessfully() {
        assertNotNull(coreModule)
        val koinApp = koinApplication {
            modules(coreModule)
        }
        assertNotNull(koinApp)
        koinApp.close()
    }
}
