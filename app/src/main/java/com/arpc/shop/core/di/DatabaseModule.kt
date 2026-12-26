package com.arpc.shop.core.di

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.arpc.shop.core.database.AppDatabase
import com.arpc.shop.core.database.IngredientCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        lateinit var db: AppDatabase
        db = Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "arpc_shop.db"
        )
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_2_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6,
                AppDatabase.MIGRATION_6_7
            )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                    super.onCreate(sqliteDb)
                    CoroutineScope(Dispatchers.IO).launch {
                        val categories = AppDatabase.DEFAULT_CATEGORIES.map {
                            IngredientCategory(name = it)
                        }
                        db.ingredientCategoryDao().insertAll(categories)
                    }
                }
            })
            .build()
        db
    }

    single { get<AppDatabase>().testDao() }
    single { get<AppDatabase>().recipeDao() }
    single { get<AppDatabase>().ingredientDao() }
    single { get<AppDatabase>().ingredientCategoryDao() }
    single { get<AppDatabase>().recipeIngredientDao() }
    single { get<AppDatabase>().recipeStepDao() }
    single { get<AppDatabase>().menuDao() }
    single { get<AppDatabase>().menuDayDao() }
    single { get<AppDatabase>().menuMealDao() }
    single { get<AppDatabase>().preparationDao() }
    single { get<AppDatabase>().shoppingDao() }
    single { get<AppDatabase>().unitConversionDao() }
    single { get<AppDatabase>().ingredientStoreUrlDao() }
}
