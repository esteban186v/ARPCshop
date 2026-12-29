package com.arpc.shop.core.repository

import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.database.IngredientDao
import com.arpc.shop.core.units.UnitFamily
import com.arpc.shop.core.units.Units
import kotlinx.coroutines.flow.Flow

interface IngredientRepository {
    suspend fun createIngredient(name: String, categoryId: Long? = null): Long
    suspend fun getByName(name: String): Ingredient?
    suspend fun getById(id: Long): Ingredient?
    fun getAllIngredients(): Flow<List<Ingredient>>

    /**
     * Fija la unidad canónica (g, ml o unidad) del ingrediente a partir de la unidad
     * con la que se usa en una receta. No sobrescribe unidades canónicas explícitas
     * distintas de la unidad por defecto.
     */
    suspend fun ensureCanonicalUnit(ingredientId: Long, unitHint: String) {}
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

    override suspend fun ensureCanonicalUnit(ingredientId: Long, unitHint: String) {
        val unit = Units.normalize(unitHint)
        val family = Units.familyOf(unit)
        if (family == UnitFamily.UNKNOWN) return

        val ingredient = ingredientDao.getById(ingredientId) ?: return
        val currentFamily = Units.familyOf(ingredient.canonicalUnit)
        val isDefault = ingredient.canonicalUnit.isBlank() ||
            Units.normalize(ingredient.canonicalUnit) == "unidad" ||
            currentFamily == UnitFamily.UNKNOWN
        if (!isDefault) return

        val canonical = Units.baseUnitFor(unit) ?: return
        if (Units.normalize(ingredient.canonicalUnit) == canonical && ingredient.unitFamily == family.key) return
        ingredientDao.updateUnitInfo(ingredientId, canonical, family.key)
    }
}
