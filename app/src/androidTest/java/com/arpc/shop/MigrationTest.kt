package com.arpc.shop

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.arpc.shop.core.database.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @Test fun directFromV2() = upgrade(false)
    @Test fun throughV3() = upgrade(true)
    @Test fun migrationFromV5ToV6() = upgradeV5ToV6()
    @Test fun migrationFromV6ToV7() = upgradeV6ToV7()
    @Test fun migrationFromV5ToV7Chain() = upgradeV5ToV7Chain()

    private fun createBaseTables(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `test_entity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        AppDatabase.MIGRATION_1_2.migrate(db)
        AppDatabase.createPlannerTables(db)
        AppDatabase.createShoppingTables(db)
    }

    private fun upgrade(viaThree: Boolean) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test-$viaThree"
        context.deleteDatabase(name)
        try {
            context.openOrCreateDatabase(name, 0, null).use {
                it.execSQL("CREATE TABLE IF NOT EXISTS `test_entity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                it.execSQL("INSERT INTO `test_entity` VALUES (1,'test',123)")
                it.version = 1
            }
            val migration = if (viaThree) AppDatabase.MIGRATION_2_3 else AppDatabase.MIGRATION_2_4
            val seed = object : androidx.room.migration.Migration(1, 2) {
                override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    AppDatabase.MIGRATION_1_2.migrate(db)
                    db.execSQL("INSERT INTO recipes VALUES (1,'Pan','Cena','Simple',10,NULL,0,0)")
                    db.execSQL("INSERT INTO recipes VALUES (2,'Pan integral','Cena','Simple',10,1,0,0)")
                }
            }
            val room = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(
                    seed,
                    migration,
                    AppDatabase.MIGRATION_3_4,
                    AppDatabase.MIGRATION_4_5,
                    AppDatabase.MIGRATION_5_6,
                    AppDatabase.MIGRATION_6_7
                ).build()
            try {
                val db = room.openHelper.writableDatabase
                assertEquals(7, db.version)
                db.query("SELECT name FROM test_entity").use {
                    check(it.moveToFirst())
                    assertEquals("test", it.getString(0))
                }
                db.query("SELECT a.name FROM recipes a JOIN recipes b ON b.originalRecipeId=a.id").use {
                    check(it.moveToFirst())
                    assertEquals("Pan", it.getString(0))
                }
                db.query("PRAGMA foreign_key_check").use { assertEquals(0, it.count) }
            } finally { room.close() }
        } finally { context.deleteDatabase(name) }
    }

    private fun upgradeV5ToV6() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test-v5-v6"
        context.deleteDatabase(name)
        try {
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(name)
                    .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                        override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                    })
                    .build()
            )
            helper.writableDatabase.use { db ->
                createBaseTables(db)
                db.execSQL("INSERT INTO `ingredients` (`id`, `name`) VALUES (10, 'Harina')")
                db.execSQL("INSERT INTO `stock_items` VALUES ('st_1', 'Harina', 2.0, 'kg', 1.0)")
                db.execSQL("INSERT INTO `shopping_items` VALUES ('sp_1', 'Harina', '500', 'g', 0, 'Mes Siguiente')")
                db.version = 5
            }

            val room = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_5_6, AppDatabase.MIGRATION_6_7).build()
            try {
                val db = room.openHelper.writableDatabase
                assertEquals(7, db.version)
                db.query("SELECT ingredientId FROM stock_items WHERE id = 'st_1'").use {
                    check(it.moveToFirst())
                    assertEquals(10L, it.getLong(0))
                }
                db.query("SELECT ingredientId, quantityValue FROM shopping_items WHERE id = 'sp_1'").use {
                    check(it.moveToFirst())
                    assertEquals(10L, it.getLong(0))
                    assertEquals(500.0, it.getDouble(1), 0.01)
                }
                db.query("SELECT factor FROM unit_conversions WHERE fromUnit = 'kg' AND toUnit = 'g'").use {
                    check(it.moveToFirst())
                    assertEquals(1000.0, it.getDouble(0), 0.01)
                }
                db.query("PRAGMA foreign_key_check").use { assertEquals(0, it.count) }
            } finally { room.close() }
        } finally { context.deleteDatabase(name) }
    }

    private fun upgradeV6ToV7() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test-v6-v7"
        context.deleteDatabase(name)
        try {
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(name)
                    .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                        override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                    })
                    .build()
            )
            helper.writableDatabase.use { db ->
                createBaseTables(db)
                // Apply v6 column alterations for ingredients, stock_items, shopping_items, unit_conversions
                AppDatabase.MIGRATION_5_6.migrate(db)

                db.execSQL("INSERT INTO `ingredients` (`id`, `name`, `canonicalUnit`, `unitFamily`) VALUES (10, 'Harina', 'g', 'masa')")
                db.execSQL("INSERT INTO `stores` (`id`, `name`, `region`, `url`) VALUES ('mercadona', 'Mercadona', 'ES', 'https://mercadona.es')")
                db.execSQL("INSERT INTO `price_observations` (`id`, `ingredientName`, `storeName`, `productUrl`, `price`, `currency`, `observedAt`, `isManual`) VALUES ('po_1', 'Harina', 'Mercadona', 'https://mercadona.es/harina', 1.20, 'EUR', 1000, 1)")
                db.version = 6
            }

            val room = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_6_7).build()
            try {
                val db = room.openHelper.writableDatabase
                assertEquals(7, db.version)
                db.query("SELECT ingredientId, storeId, url, lastPrice, packageQuantity FROM ingredient_store_urls WHERE url = 'https://mercadona.es/harina'").use {
                    check(it.moveToFirst())
                    assertEquals(10L, it.getLong(0))
                    assertEquals("mercadona", it.getString(1))
                    assertEquals("https://mercadona.es/harina", it.getString(2))
                    assertEquals(1.20, it.getDouble(3), 0.01)
                    assertEquals(0.0, it.getDouble(4), 0.01)
                }
                db.query("PRAGMA foreign_key_check").use { assertEquals(0, it.count) }
            } finally { room.close() }
        } finally { context.deleteDatabase(name) }
    }

    private fun upgradeV5ToV7Chain() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test-v5-v7-chain"
        context.deleteDatabase(name)
        try {
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(name)
                    .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {}
                        override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                    })
                    .build()
            )
            helper.writableDatabase.use { db ->
                createBaseTables(db)
                db.execSQL("INSERT INTO `ingredients` (`id`, `name`) VALUES (10, 'Harina')")
                db.execSQL("INSERT INTO `stock_items` VALUES ('st_1', 'Harina', 2.0, 'kg', 1.0)")
                db.execSQL("INSERT INTO `stock_items` VALUES ('st_2', 'Azucar Moreno Desconocido', 1.0, 'kg', 0.5)")
                db.execSQL("INSERT INTO `shopping_items` VALUES ('sp_1', 'Harina', '500', 'g', 0, 'Mes Siguiente')")
                db.execSQL("INSERT INTO `stores` (`id`, `name`, `region`, `url`) VALUES ('mercadona', 'Mercadona', 'ES', 'https://mercadona.es')")
                db.execSQL("INSERT INTO `price_observations` (`id`, `ingredientName`, `storeName`, `productUrl`, `price`, `currency`, `observedAt`, `isManual`) VALUES ('po_1', 'Harina', 'Mercadona', 'https://mercadona.es/harina', 1.20, 'EUR', 1000, 1)")
                db.version = 5
            }

            val room = Room.databaseBuilder(context, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_5_6, AppDatabase.MIGRATION_6_7).build()
            try {
                val db = room.openHelper.writableDatabase
                assertEquals(7, db.version)

                // 1. Matched ingredientId
                db.query("SELECT ingredientId FROM stock_items WHERE id = 'st_1'").use {
                    check(it.moveToFirst())
                    assertEquals(10L, it.getLong(0))
                }

                // 2. Unmatched row keeps ingredientId NULL
                db.query("SELECT ingredientId FROM stock_items WHERE id = 'st_2'").use {
                    check(it.moveToFirst())
                    assertEquals(true, it.isNull(0))
                }

                // 3. quantityValue parsed
                db.query("SELECT ingredientId, quantityValue FROM shopping_items WHERE id = 'sp_1'").use {
                    check(it.moveToFirst())
                    assertEquals(10L, it.getLong(0))
                    assertEquals(500.0, it.getDouble(1), 0.01)
                }

                // 4. Universal conversions seeded
                db.query("SELECT factor FROM unit_conversions WHERE fromUnit = 'kg' AND toUnit = 'g'").use {
                    check(it.moveToFirst())
                    assertEquals(1000.0, it.getDouble(0), 0.01)
                }

                // 5. v6->v7 migrated price_observation url
                db.query("SELECT ingredientId, storeId, url FROM ingredient_store_urls WHERE url = 'https://mercadona.es/harina'").use {
                    check(it.moveToFirst())
                    assertEquals(10L, it.getLong(0))
                    assertEquals("mercadona", it.getString(1))
                }

                db.query("PRAGMA foreign_key_check").use { assertEquals(0, it.count) }
            } finally { room.close() }
        } finally { context.deleteDatabase(name) }
    }
}
