package com.arpc.shop.core.repository

import com.arpc.shop.core.database.Recipe
import com.arpc.shop.core.database.RecipeDao
import com.arpc.shop.core.database.RecipeFull
import com.arpc.shop.core.database.RecipeIngredient
import com.arpc.shop.core.database.RecipeIngredientDao
import com.arpc.shop.core.database.RecipeStep
import com.arpc.shop.core.database.RecipeStepDao
import com.arpc.shop.core.database.RecipeWithVariants
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    suspend fun createRecipe(
        recipe: Recipe,
        ingredients: List<Pair<Long, Pair<String, String>>>,
        steps: List<String>
    ): Long

    suspend fun updateRecipe(
        recipe: Recipe,
        ingredients: List<Pair<Long, Pair<String, String>>>,
        steps: List<String>
    )

    suspend fun deleteRecipe(id: Long)
    suspend fun getRecipeById(id: Long): Recipe?
    suspend fun getRecipeFull(id: Long): RecipeFull?
    fun getAllRecipes(): Flow<List<Recipe>>
    fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>>
}

class RecipeRepositoryImpl(
    private val recipeDao: RecipeDao,
    private val recipeIngredientDao: RecipeIngredientDao,
    private val recipeStepDao: RecipeStepDao
) : RecipeRepository {

    override suspend fun createRecipe(
        recipe: Recipe,
        ingredients: List<Pair<Long, Pair<String, String>>>,
        steps: List<String>
    ): Long {
        val recipeId = recipeDao.insert(recipe)

        if (ingredients.isNotEmpty()) {
            val recipeIngredients = ingredients.map { (ingredientId, pair) ->
                RecipeIngredient(
                    recipeId = recipeId,
                    ingredientId = ingredientId,
                    quantity = pair.first,
                    unit = pair.second
                )
            }
            recipeIngredientDao.insertAll(recipeIngredients)
        }

        if (steps.isNotEmpty()) {
            val recipeSteps = steps.mapIndexed { index, text ->
                RecipeStep(
                    recipeId = recipeId,
                    orderIndex = index + 1,
                    text = text
                )
            }
            recipeStepDao.insertAll(recipeSteps)
        }

        return recipeId
    }

    override suspend fun updateRecipe(
        recipe: Recipe,
        ingredients: List<Pair<Long, Pair<String, String>>>,
        steps: List<String>
    ) {
        recipeDao.update(recipe)

        recipeIngredientDao.deleteByRecipeId(recipe.id)
        if (ingredients.isNotEmpty()) {
            val recipeIngredients = ingredients.map { (ingredientId, pair) ->
                RecipeIngredient(
                    recipeId = recipe.id,
                    ingredientId = ingredientId,
                    quantity = pair.first,
                    unit = pair.second
                )
            }
            recipeIngredientDao.insertAll(recipeIngredients)
        }

        recipeStepDao.deleteByRecipeId(recipe.id)
        if (steps.isNotEmpty()) {
            val recipeSteps = steps.mapIndexed { index, text ->
                RecipeStep(
                    recipeId = recipe.id,
                    orderIndex = index + 1,
                    text = text
                )
            }
            recipeStepDao.insertAll(recipeSteps)
        }
    }

    override suspend fun deleteRecipe(id: Long) {
        recipeDao.deleteById(id)
    }

    override suspend fun getRecipeById(id: Long): Recipe? {
        return recipeDao.getById(id)
    }

    override suspend fun getRecipeFull(id: Long): RecipeFull? {
        return recipeDao.getByIdFull(id)
    }

    override fun getAllRecipes(): Flow<List<Recipe>> {
        return recipeDao.getAll()
    }

    override fun getRecipesWithVariants(): Flow<List<RecipeWithVariants>> {
        return recipeDao.getRecipesWithVariants()
    }
}
