package com.arpc.shop.core.di

import com.arpc.shop.core.datastore.UserPreferences
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataStoreModule = module {
    single { UserPreferences(androidContext()) }
}
