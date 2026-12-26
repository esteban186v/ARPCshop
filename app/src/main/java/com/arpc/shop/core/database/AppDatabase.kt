package com.arpc.shop.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TestEntity::class,
        Recipe::class,
        Ingredient::class,
        IngredientCategory::class,
        RecipeIngredient::class,
        RecipeStep::class,
        Menu::class,
        MenuDay::class,
        MenuMeal::class,
        Preparation::class,
        ShoppingItemEntity::class,
        StockItemEntity::class,
        StockAdjustmentEntity::class,
        StoreEntity::class,
        PriceObservationEntity::class,
        UnitConversionEntity::class,
        IngredientStoreUrlEntity::class
    ],
    version = 7,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun testDao(): TestDao
    abstract fun recipeDao(): RecipeDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun ingredientCategoryDao(): IngredientCategoryDao
    abstract fun recipeIngredientDao(): RecipeIngredientDao
    abstract fun recipeStepDao(): RecipeStepDao
    abstract fun menuDao(): MenuDao
    abstract fun menuDayDao(): MenuDayDao
    abstract fun menuMealDao(): MenuMealDao
    abstract fun preparationDao(): PreparationDao
    abstract fun shoppingDao(): ShoppingDao
    abstract fun unitConversionDao(): UnitConversionDao
    abstract fun ingredientStoreUrlDao(): IngredientStoreUrlDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `recipes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `prepTimeMinutes` INTEGER NOT NULL,
                        `originalRecipeId` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`originalRecipeId`) REFERENCES `recipes`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipes_originalRecipeId` ON `recipes` (`originalRecipeId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `ingredient_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `ingredients` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `categoryId` INTEGER,
                        FOREIGN KEY(`categoryId`) REFERENCES `ingredient_categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ingredients_categoryId` ON `ingredients` (`categoryId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `recipe_ingredients` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `recipeId` INTEGER NOT NULL,
                        `ingredientId` INTEGER NOT NULL,
                        `quantity` TEXT NOT NULL,
                        `unit` TEXT NOT NULL,
                        FOREIGN KEY(`recipeId`) REFERENCES `recipes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`ingredientId`) REFERENCES `ingredients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipe_ingredients_recipeId` ON `recipe_ingredients` (`recipeId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipe_ingredients_ingredientId` ON `recipe_ingredients` (`ingredientId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `recipe_steps` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `recipeId` INTEGER NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        FOREIGN KEY(`recipeId`) REFERENCES `recipes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipe_steps_recipeId` ON `recipe_steps` (`recipeId`)")
            }
        }

        fun createPlannerTables(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `menus` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `startDate` INTEGER NOT NULL,
                    `endDate` INTEGER NOT NULL,
                    `isTemplate` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL
                )
            """.trimIndent())

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `menu_days` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `menuId` INTEGER NOT NULL,
                    `date` INTEGER NOT NULL,
                    `dayOfWeek` INTEGER NOT NULL,
                    FOREIGN KEY(`menuId`) REFERENCES `menus`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
            """.trimIndent())
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_days_menuId` ON `menu_days` (`menuId`)")

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `menu_meals` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `menuDayId` INTEGER NOT NULL,
                    `mealType` TEXT NOT NULL,
                    `recipeId` INTEGER,
                    FOREIGN KEY(`menuDayId`) REFERENCES `menu_days`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`recipeId`) REFERENCES `recipes`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                )
            """.trimIndent())
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_meals_menuDayId` ON `menu_meals` (`menuDayId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_menu_meals_recipeId` ON `menu_meals` (`recipeId`)")

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `preparations` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `menuMealId` INTEGER NOT NULL,
                    `preparedAt` INTEGER NOT NULL,
                    `confirmed` INTEGER NOT NULL,
                    FOREIGN KEY(`menuMealId`) REFERENCES `menu_meals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
            """.trimIndent())
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_preparations_menuMealId` ON `preparations` (`menuMealId`)")
        }

        fun createShoppingTables(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `shopping_items` (
                    `id` TEXT PRIMARY KEY NOT NULL,
                    `ingredientName` TEXT NOT NULL,
                    `quantity` TEXT NOT NULL,
                    `unit` TEXT NOT NULL,
                    `isPurchased` INTEGER NOT NULL,
                    `periodName` TEXT NOT NULL
                )
            """.trimIndent())

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `stock_items` (
                    `id` TEXT PRIMARY KEY NOT NULL,
                    `ingredientName` TEXT NOT NULL,
                    `currentStock` REAL NOT NULL,
                    `unit` TEXT NOT NULL,
                    `minThreshold` REAL NOT NULL
                )
            """.trimIndent())

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `stock_adjustments` (
                    `id` TEXT PRIMARY KEY NOT NULL,
                    `stockItemId` TEXT NOT NULL,
                    `amount` REAL NOT NULL,
                    `origin` TEXT NOT NULL,
                    `dateTimestamp` INTEGER NOT NULL,
                    FOREIGN KEY(`stockItemId`) REFERENCES `stock_items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
            """.trimIndent())
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_adjustments_stockItemId` ON `stock_adjustments` (`stockItemId`)")

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `stores` (
                    `id` TEXT PRIMARY KEY NOT NULL,
                    `name` TEXT NOT NULL,
                    `region` TEXT NOT NULL,
                    `url` TEXT NOT NULL
                )
            """.trimIndent())

            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `price_observations` (
                    `id` TEXT PRIMARY KEY NOT NULL,
                    `ingredientName` TEXT NOT NULL,
                    `storeName` TEXT NOT NULL,
                    `productUrl` TEXT NOT NULL,
                    `price` REAL NOT NULL,
                    `currency` TEXT NOT NULL,
                    `observedAt` INTEGER NOT NULL,
                    `isManual` INTEGER NOT NULL
                )
            """.trimIndent())
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createPlannerTables(db)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createPlannerTables(db)
            }
        }

        val MIGRATION_2_4 = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createPlannerTables(db)
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createShoppingTables(db)
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `ingredients` ADD COLUMN `canonicalUnit` TEXT NOT NULL DEFAULT 'unidad'")
                db.execSQL("ALTER TABLE `ingredients` ADD COLUMN `unitFamily` TEXT NOT NULL DEFAULT 'contable'")

                db.execSQL("ALTER TABLE `stock_items` ADD COLUMN `ingredientId` INTEGER DEFAULT NULL REFERENCES `ingredients`(`id`) ON DELETE SET NULL")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_items_ingredientId` ON `stock_items` (`ingredientId`)")

                db.execSQL("ALTER TABLE `shopping_items` ADD COLUMN `ingredientId` INTEGER DEFAULT NULL REFERENCES `ingredients`(`id`) ON DELETE SET NULL")
                db.execSQL("ALTER TABLE `shopping_items` ADD COLUMN `quantityValue` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `shopping_items` ADD COLUMN `stockAtGeneration` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `shopping_items` ADD COLUMN `minAtGeneration` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `shopping_items` ADD COLUMN `toBuyQuantity` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_shopping_items_ingredientId` ON `shopping_items` (`ingredientId`)")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `unit_conversions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `fromUnit` TEXT NOT NULL,
                        `toUnit` TEXT NOT NULL,
                        `factor` REAL NOT NULL,
                        `ingredientId` INTEGER,
                        FOREIGN KEY(`ingredientId`) REFERENCES `ingredients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_unit_conversions_ingredientId` ON `unit_conversions` (`ingredientId`)")

                db.execSQL("INSERT INTO `unit_conversions` (`fromUnit`, `toUnit`, `factor`, `ingredientId`) VALUES ('kg', 'g', 1000.0, NULL)")
                db.execSQL("INSERT INTO `unit_conversions` (`fromUnit`, `toUnit`, `factor`, `ingredientId`) VALUES ('g', 'g', 1.0, NULL)")
                db.execSQL("INSERT INTO `unit_conversions` (`fromUnit`, `toUnit`, `factor`, `ingredientId`) VALUES ('mg', 'g', 0.001, NULL)")
                db.execSQL("INSERT INTO `unit_conversions` (`fromUnit`, `toUnit`, `factor`, `ingredientId`) VALUES ('l', 'ml', 1000.0, NULL)")
                db.execSQL("INSERT INTO `unit_conversions` (`fromUnit`, `toUnit`, `factor`, `ingredientId`) VALUES ('ml', 'ml', 1.0, NULL)")
                db.execSQL("INSERT INTO `unit_conversions` (`fromUnit`, `toUnit`, `factor`, `ingredientId`) VALUES ('unidad', 'unidad', 1.0, NULL)")

                db.execSQL("""
                    UPDATE stock_items
                    SET ingredientId = (
                        SELECT id FROM ingredients
                        WHERE LOWER(TRIM(ingredients.name)) = LOWER(TRIM(stock_items.ingredientName))
                        LIMIT 1
                    )
                """.trimIndent())

                db.execSQL("""
                    UPDATE shopping_items
                    SET ingredientId = (
                        SELECT id FROM ingredients
                        WHERE LOWER(TRIM(ingredients.name)) = LOWER(TRIM(shopping_items.ingredientName))
                        LIMIT 1
                    )
                """.trimIndent())

                db.execSQL("""
                    UPDATE shopping_items
                    SET quantityValue = CAST(quantity AS REAL)
                    WHERE CAST(quantity AS REAL) IS NOT NULL
                """.trimIndent())

                val unmappedStock = db.query("SELECT COUNT(*) FROM stock_items WHERE ingredientId IS NULL").use {
                    if (it.moveToFirst()) it.getInt(0) else 0
                }
                val unmappedShopping = db.query("SELECT COUNT(*) FROM shopping_items WHERE ingredientId IS NULL").use {
                    if (it.moveToFirst()) it.getInt(0) else 0
                }

                android.util.Log.i("Migration_5_6", "Unmapped rows during migration: Stock=$unmappedStock, Shopping=$unmappedShopping")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `ingredient_store_urls` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ingredientId` INTEGER NOT NULL,
                        `storeId` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `packageQuantity` REAL NOT NULL,
                        `packageUnit` TEXT NOT NULL,
                        `label` TEXT NOT NULL DEFAULT '',
                        `lastPrice` REAL,
                        `lastUnitPrice` REAL,
                        `currency` TEXT NOT NULL DEFAULT 'EUR',
                        `lastCheckedAt` INTEGER,
                        `lastStatus` TEXT NOT NULL DEFAULT 'PENDING',
                        `lastError` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`ingredientId`) REFERENCES `ingredients`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`storeId`) REFERENCES `stores`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ingredient_store_urls_ingredientId` ON `ingredient_store_urls` (`ingredientId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_ingredient_store_urls_storeId` ON `ingredient_store_urls` (`storeId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ingredient_store_urls_ingredientId_storeId_url` ON `ingredient_store_urls` (`ingredientId`, `storeId`, `url`)")

                db.execSQL("""
                    INSERT OR IGNORE INTO `ingredient_store_urls` (
                        `ingredientId`, `storeId`, `url`, `packageQuantity`, `packageUnit`, `label`, `lastPrice`, `currency`, `lastCheckedAt`, `lastStatus`
                    )
                    SELECT
                        i.id AS ingredientId,
                        s.id AS storeId,
                        po.productUrl AS url,
                        0.0 AS packageQuantity,
                        'g' AS packageUnit,
                        '' AS label,
                        po.price AS lastPrice,
                        po.currency AS currency,
                        po.observedAt AS lastCheckedAt,
                        'PENDING' AS lastStatus
                    FROM price_observations po
                    JOIN ingredients i ON LOWER(TRIM(i.name)) = LOWER(TRIM(po.ingredientName))
                    JOIN stores s ON LOWER(TRIM(s.name)) = LOWER(TRIM(po.storeName))
                    WHERE po.productUrl IS NOT NULL AND LENGTH(TRIM(po.productUrl)) > 0
                """.trimIndent())

                val unmigratedPrices = db.query("""
                    SELECT COUNT(*) FROM price_observations po
                    WHERE po.productUrl IS NOT NULL AND LENGTH(TRIM(po.productUrl)) > 0
                    AND NOT EXISTS (
                        SELECT 1 FROM ingredients i JOIN stores s ON LOWER(TRIM(i.name)) = LOWER(TRIM(po.ingredientName)) AND LOWER(TRIM(s.name)) = LOWER(TRIM(po.storeName))
                    )
                """.trimIndent()).use {
                    if (it.moveToFirst()) it.getInt(0) else 0
                }

                android.util.Log.i("Migration_6_7", "Unmigrated price observations: $unmigratedPrices")
            }
        }

        val DEFAULT_CATEGORIES = listOf(
            "Lácteos", "Verduras", "Frutas", "Carnes",
            "Pescados", "Granos", "Especias", "Otros"
        )
    }
}
