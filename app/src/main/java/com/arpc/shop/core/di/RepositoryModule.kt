package com.arpc.shop.core.di

import com.arpc.shop.core.repository.IngredientCategoryRepository
import com.arpc.shop.core.repository.IngredientCategoryRepositoryImpl
import com.arpc.shop.core.repository.IngredientRepository
import com.arpc.shop.core.repository.IngredientRepositoryImpl
import com.arpc.shop.core.repository.RecipeRepository
import com.arpc.shop.core.repository.RecipeRepositoryImpl
import com.arpc.shop.core.repository.ShoppingRepository
import com.arpc.shop.core.repository.ShoppingRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<RecipeRepository> { RecipeRepositoryImpl(get(), get(), get()) }
    single<IngredientRepository> { IngredientRepositoryImpl(get()) }
    single<IngredientCategoryRepository> { IngredientCategoryRepositoryImpl(get()) }
    single<ShoppingRepository> { ShoppingRepositoryImpl(get(), get(), get()) }
}
