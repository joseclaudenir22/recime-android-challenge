package com.josecordeiro.recimecodingchallenge.core.domain.repository

import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery

interface RecipeRepository {
    suspend fun search(query: RecipeSearchQuery): DomainResult<List<Recipe>, NetworkError>

    suspend fun getRecipe(id: String): DomainResult<Recipe, NetworkError>

    suspend fun getPopularIngredients(): DomainResult<List<PopularIngredient>, NetworkError>
}
