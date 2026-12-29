package com.arpc.shop.core.di

import com.arpc.shop.features.home.HomeStockViewModel
import com.arpc.shop.features.home.HomeViewModel
import com.arpc.shop.features.recetario.RecipeDetailViewModel
import com.arpc.shop.features.recetario.RecipeListViewModel
import com.arpc.shop.features.recetario.form.RecipeFormViewModel
import com.arpc.shop.features.recetario.importing.RecipeImportViewModel
import com.arpc.shop.features.recetario.importing.RecipeParserService
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recetarioModule = module {
    single { RecipeParserService(get(), get()) }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { HomeStockViewModel(get()) }
    viewModel { RecipeListViewModel(get()) }
    viewModel { RecipeDetailViewModel(get()) }
    viewModel { RecipeFormViewModel(get(), get(), get()) }
    viewModel { RecipeImportViewModel(get()) }
}
