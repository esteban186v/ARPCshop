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
        PriceObservationEntity::class
    ],
    version = 5,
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

        val DEFAULT_CATEGORIES = listOf(
            "Lácteos", "Verduras", "Frutas", "Carnes",
            "Pescados", "Granos", "Especias", "Otros"
        )
    }
}
