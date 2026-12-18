package com.arpc.shop.core.di

import com.arpc.shop.features.home.HomeViewModel
import com.arpc.shop.features.recetario.RecipeDetailViewModel
import com.arpc.shop.features.recetario.RecipeListViewModel
import com.arpc.shop.features.recetario.form.RecipeFormViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recetarioModule = module {
    viewModel { HomeViewModel(get()) }
    viewModel { RecipeListViewModel(get()) }
    viewModel { RecipeDetailViewModel(get()) }
    viewModel { RecipeFormViewModel(get(), get(), get()) }
}
