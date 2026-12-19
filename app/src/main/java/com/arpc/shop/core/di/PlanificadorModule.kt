package com.arpc.shop.core.di

import com.arpc.shop.core.repository.MenuRepository
import com.arpc.shop.core.repository.MenuRepositoryImpl
import com.arpc.shop.core.repository.MenuTemplateRepository
import com.arpc.shop.core.repository.MenuTemplateRepositoryImpl
import com.arpc.shop.features.planificador.MenuFormViewModel
import com.arpc.shop.features.planificador.MenuListViewModel
import com.arpc.shop.features.planificador.detail.MenuDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val planificadorModule = module {
    single<MenuRepository> { MenuRepositoryImpl(get(), get(), get(), get()) }
    single<MenuTemplateRepository> { MenuTemplateRepositoryImpl(get(), get(), get()) }
    viewModel { MenuListViewModel(get()) }
    viewModel { MenuFormViewModel(get()) }
    viewModel { parameters -> MenuDetailViewModel(parameters.get(), get(), get(), get()) }
}
