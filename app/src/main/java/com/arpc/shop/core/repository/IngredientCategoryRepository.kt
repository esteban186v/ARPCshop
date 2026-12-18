package com.arpc.shop.core.repository

import com.arpc.shop.core.database.IngredientCategory
import com.arpc.shop.core.database.IngredientCategoryDao
import kotlinx.coroutines.flow.Flow

interface IngredientCategoryRepository {
    suspend fun createCategory(name: String): Long
    suspend fun getByName(name: String): IngredientCategory?
    fun getAllCategories(): Flow<List<IngredientCategory>>
}

class IngredientCategoryRepositoryImpl(
    private val ingredientCategoryDao: IngredientCategoryDao
) : IngredientCategoryRepository {

    override suspend fun createCategory(name: String): Long {
        val existing = ingredientCategoryDao.getByName(name)
        if (existing != null) {
            return existing.id
        }
        return ingredientCategoryDao.insert(IngredientCategory(name = name))
    }

    override suspend fun getByName(name: String): IngredientCategory? {
        return ingredientCategoryDao.getByName(name)
    }

    override fun getAllCategories(): Flow<List<IngredientCategory>> {
        return ingredientCategoryDao.getAll()
    }
}
