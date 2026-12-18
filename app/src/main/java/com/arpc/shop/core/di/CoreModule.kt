package com.arpc.shop.core.di

import org.koin.dsl.module

val coreModule = module {
    includes(databaseModule, dataStoreModule, repositoryModule, recetarioModule, planificadorModule)
}
