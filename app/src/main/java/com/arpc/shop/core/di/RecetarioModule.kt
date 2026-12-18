package com.arpc.shop.core.di

import com.arpc.shop.features.recetario.RecipeDetailViewModel
import com.arpc.shop.features.recetario.RecipeListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recetarioModule = module {
    viewModel { RecipeListViewModel(get()) }
    viewModel { RecipeDetailViewModel(get()) }
}
