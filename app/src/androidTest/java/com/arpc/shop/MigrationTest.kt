package com.arpc.shop

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.arpc.shop.core.database.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Test

class MigrationTest {
    @Test fun directFromV2() = upgrade(false)
    @Test fun throughV3() = upgrade(true)

    private fun upgrade(viaThree: Boolean) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test-$viaThree"
        context.deleteDatabase(name)
        try {
            context.openOrCreateDatabase(name, 0, null).use {
                it.execSQL("CREATE TABLE test_entity (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                it.execSQL("INSERT INTO test_entity VALUES (1,'test',123)")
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
                .addMigrations(seed, migration, AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5).build()
            try {
                val db = room.openHelper.writableDatabase
                assertEquals(5, db.version)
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
}
