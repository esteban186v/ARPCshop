package com.arpc.shop

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.arpc.shop.core.database.AppDatabase
import com.arpc.shop.core.database.PriceObservationEntity
import com.arpc.shop.core.database.ShoppingItemEntity
import com.arpc.shop.core.database.StockAdjustmentEntity
import com.arpc.shop.core.database.StockItemEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.repository.ShoppingRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPersistenceTest {

    private val dbName = "real_room_persistence_test.db"

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(dbName)
    }

    @After
    fun tearDown() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(dbName)
    }

    private fun openDatabase(): AppDatabase {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        return Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_2_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6,
                AppDatabase.MIGRATION_6_7
            )
            .build()
    }

    @Test
    fun verifyRealDiskPersistenceAcrossDatabaseReopen() = runBlocking {
        // Step 1: Open real disk database and insert items
        var db = openDatabase()
        var repo = ShoppingRepositoryImpl(db.shoppingDao(), db.unitConversionDao(), db.ingredientStoreUrlDao())

        val shoppingItem = ShoppingItemEntity(
            id = "disk_shop_1",
            ingredientName = "Aceite de Oliva",
            quantity = "2",
            unit = "l",
            isPurchased = false,
            periodName = "Programado para el mes siguiente"
        )
        repo.saveShoppingItems(listOf(shoppingItem))

        val stockItem = StockItemEntity(
            id = "disk_stock_1",
            ingredientName = "Arroz",
            currentStock = 5.0,
            unit = "kg",
            minThreshold = 1.0
        )
        repo.saveStockItem(stockItem)

        val adjustment = StockAdjustmentEntity(
            id = "disk_adj_1",
            stockItemId = "disk_stock_1",
            amount = 2.0,
            origin = "Carga inicial",
            dateTimestamp = System.currentTimeMillis()
        )
        repo.addAdjustment(adjustment)

        val store = StoreEntity(
            id = "disk_store_1",
            name = "Carrefour",
            region = "ES",
            url = "https://www.carrefour.es"
        )
        repo.addStore(store)

        val priceObs = PriceObservationEntity(
            id = "disk_price_1",
            ingredientName = "Aceite de Oliva",
            storeName = "Carrefour",
            productUrl = "https://www.carrefour.es/aceite",
            price = 9.99,
            currency = "EUR",
            observedAt = System.currentTimeMillis(),
            isManual = true
        )
        repo.addPriceObservation(priceObs)

        // Step 2: Force close database (simulates force quit)
        db.close()

        // Step 3: Reopen database from disk and verify persistence
        db = openDatabase()
        repo = ShoppingRepositoryImpl(db.shoppingDao(), db.unitConversionDao(), db.ingredientStoreUrlDao())

        val items = repo.getShoppingItems().first()
        assertEquals(1, items.size)
        assertEquals("Aceite de Oliva", items[0].ingredientName)

        val stocks = repo.getStockItems().first()
        assertEquals(1, stocks.size)
        assertEquals("Arroz", stocks[0].ingredientName)
        assertEquals(5.0, stocks[0].currentStock, 0.01)

        val adjustments = repo.getAdjustments("disk_stock_1")
        assertEquals(1, adjustments.size)
        assertEquals("Carga inicial", adjustments[0].origin)

        val stores = repo.getStores().first()
        assertEquals(1, stores.size)
        assertEquals("Carrefour", stores[0].name)

        val prices = repo.getPriceObservations().first()
        assertEquals(1, prices.size)
        assertEquals(9.99, prices[0].price, 0.01)
        assertTrue(prices[0].isManual)

        // Step 4: Perform a stock reversion and toggle purchase status
        repo.updatePurchasedStatus("disk_shop_1", true)
        repo.revertAdjustment("disk_adj_1", "disk_stock_1", 5.0, 2.0)

        // Step 5: Force close again
        db.close()

        // Step 6: Reopen and verify reverted state on disk
        db = openDatabase()
        repo = ShoppingRepositoryImpl(db.shoppingDao(), db.unitConversionDao(), db.ingredientStoreUrlDao())

        val updatedItems = repo.getShoppingItems().first()
        assertEquals(true, updatedItems[0].isPurchased)

        val updatedStocks = repo.getStockItems().first()
        assertEquals(3.0, updatedStocks[0].currentStock, 0.01)

        val updatedAdjustments = repo.getAdjustments("disk_stock_1")
        assertTrue(updatedAdjustments.isEmpty())

        db.close()
    }
}
