package com.arpc.shop.core.di

import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.MenuRepositoryImpl
import com.arpc.shop.core.repository.MenuTemplateRepository
import com.arpc.shop.core.repository.MenuTemplateRepositoryImpl
import org.koin.dsl.module

val planificadorModule = module {
    single<MenuRepository> { MenuRepositoryImpl(get(), get(), get(), get()) }
    single<MenuTemplateRepository> { MenuTemplateRepositoryImpl(get(), get(), get()) }
}
