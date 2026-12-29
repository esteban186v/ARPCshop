package com.arpc.shop.core.di

import com.arpc.shop.core.price.PriceFetcher
import com.arpc.shop.core.price.PriceRefreshService
import org.koin.dsl.module

val coreModule = module {
    includes(databaseModule, dataStoreModule, repositoryModule, recetarioModule, planificadorModule)

    single { PriceFetcher() }
    single { PriceRefreshService(get(), get(), get()) }
}
