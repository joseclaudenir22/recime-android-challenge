package com.josecordeiro.recimecodingchallenge.core.data.remote

import com.josecordeiro.recimecodingchallenge.core.data.dto.IngredientsResponseDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipeDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipesResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApi {

    @GET(RECIPES_PATH)
    suspend fun search(
        @Query(PARAM_QUERY) query: String? = null,
        @Query(PARAM_VEGETARIAN) vegetarian: Boolean? = null,
        @Query(PARAM_MIN_SERVINGS) minServings: Int? = null,
        @Query(PARAM_INCLUDE) includedIngredients: List<String> = emptyList(),
        @Query(PARAM_EXCLUDE) excludedIngredients: List<String> = emptyList()
    ): RecipesResponseDto

    @GET("$RECIPES_PATH/{$PARAM_ID}")
    suspend fun getRecipe(@Path(PARAM_ID) id: String): RecipeDto

    @GET(INGREDIENTS_PATH)
    suspend fun getPopularIngredients(): IngredientsResponseDto

    companion object {
        const val JSON_CONTENT_TYPE = "application/json"
        const val RECIPES_PATH = "recipes"
        const val INGREDIENTS_PATH = "ingredients"
        const val PARAM_ID = "id"
        const val PARAM_QUERY = "q"
        const val PARAM_VEGETARIAN = "vegetarian"
        const val PARAM_MIN_SERVINGS = "minServings"
        const val PARAM_INCLUDE = "include"
        const val PARAM_EXCLUDE = "exclude"
    }
}
