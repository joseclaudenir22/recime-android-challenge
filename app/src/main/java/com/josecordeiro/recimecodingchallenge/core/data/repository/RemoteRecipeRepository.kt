package com.josecordeiro.recimecodingchallenge.core.data.repository

import com.josecordeiro.recimecodingchallenge.core.data.mapper.toDomain
import com.josecordeiro.recimecodingchallenge.core.data.remote.RecipeApi
import com.josecordeiro.recimecodingchallenge.core.data.remote.safeApiCall
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.repository.RecipeRepository
import javax.inject.Inject

class RemoteRecipeRepository @Inject constructor(private val api: RecipeApi) : RecipeRepository {

    override suspend fun search(query: RecipeSearchQuery): DomainResult<List<Recipe>, NetworkError> = safeApiCall {
        api.search(
            query = query.text.trim().ifEmpty { null },
            vegetarian = query.onlyVegetarian.takeIf { it },
            minServings = query.minServings.min,
            includedIngredients = query.includedIngredients.toList(),
            excludedIngredients = query.excludedIngredients.toList()
        ).recipes.map { it.toDomain() }
    }

    override suspend fun getRecipe(id: String): DomainResult<Recipe, NetworkError> =
        safeApiCall { api.getRecipe(id).toDomain() }

    override suspend fun getPopularIngredients(): DomainResult<List<PopularIngredient>, NetworkError> =
        safeApiCall { api.getPopularIngredients().ingredients.map { it.toDomain() } }
}
