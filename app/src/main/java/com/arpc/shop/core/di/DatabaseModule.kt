package com.arpc.shop.core.di

import androidx.room.Room
import com.arpc.shop.core.database.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "arpc_shop.db"
        ).build()
    }
    single { get<AppDatabase>().testDao() }
}
