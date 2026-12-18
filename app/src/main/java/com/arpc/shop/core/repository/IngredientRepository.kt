package com.arpc.shop.core.repository

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientDao
import kotlinx.coroutines.flow.Flow

interface IngredientRepository {
    suspend fun createIngredient(name: String, categoryId: Long? = null): Long
    suspend fun getByName(name: String): Ingredient?
    suspend fun getById(id: Long): Ingredient?
    fun getAllIngredients(): Flow<List<Ingredient>>
}

class IngredientRepositoryImpl(
    private val ingredientDao: IngredientDao
) : IngredientRepository {

    override suspend fun createIngredient(name: String, categoryId: Long?): Long {
        val existing = ingredientDao.getByName(name)
        if (existing != null) {
            return existing.id
        }
        return ingredientDao.insert(Ingredient(name = name, categoryId = categoryId))
    }

    override suspend fun getByName(name: String): Ingredient? {
        return ingredientDao.getByName(name)
    }

    override suspend fun getById(id: Long): Ingredient? {
        return ingredientDao.getById(id)
    }

    override fun getAllIngredients(): Flow<List<Ingredient>> {
        return ingredientDao.getAll()
    }
}
