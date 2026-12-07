package com.josecordeiro.recimecodingchallenge.core.data.repository

import com.josecordeiro.recimecodingchallenge.core.data.dto.IngredientsResponseDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.PopularIngredientDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipeDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipesResponseDto
import com.josecordeiro.recimecodingchallenge.core.data.remote.RecipeApi

class FakeRecipeApi(var recipes: List<RecipeDto> = emptyList(), var failure: Exception? = null) : RecipeApi {

    var lastSearch: SearchCall? = null
        private set

    override suspend fun search(
        query: String?,
        vegetarian: Boolean?,
        minServings: Int?,
        includedIngredients: List<String>,
        excludedIngredients: List<String>
    ): RecipesResponseDto {
        lastSearch = SearchCall(
            query,
            vegetarian,
            minServings,
            includedIngredients,
            excludedIngredients
        )
        failure?.let { throw it }
        return RecipesResponseDto(recipes = recipes, total = recipes.size)
    }

    override suspend fun getRecipe(id: String): RecipeDto {
        failure?.let { throw it }
        return recipes.firstOrNull { it.id == id } ?: throw httpException(code = 404)
    }

    override suspend fun getPopularIngredients(): IngredientsResponseDto {
        failure?.let { throw it }
        return IngredientsResponseDto(ingredients = listOf(PopularIngredientDto(name = "egg", emoji = "🥚")))
    }

    data class SearchCall(
        val query: String?,
        val vegetarian: Boolean?,
        val minServings: Int?,
        val includedIngredients: List<String>,
        val excludedIngredients: List<String>
    )
}
