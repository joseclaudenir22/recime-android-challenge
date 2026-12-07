package com.josecordeiro.recimecodingchallenge.feature.search.ui

import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery

data class SearchUiState(
    val query: RecipeSearchQuery = RecipeSearchQuery(),
    val status: SearchStatus = SearchStatus.Idle,
    val sheet: FilterSheet? = null,
    val ingredientOptions: IngredientOptions = IngredientOptions.Loading
)

sealed interface SearchStatus {
    data object Idle : SearchStatus
    data object Loading : SearchStatus
    data class Success(val recipes: List<Recipe>) : SearchStatus
    data object Empty : SearchStatus
    data class Error(val error: NetworkError) : SearchStatus
}

sealed interface FilterSheet {
    data object Servings : FilterSheet
    data class Ingredients(val included: Set<String>, val excluded: Set<String>) : FilterSheet
}

sealed interface IngredientOptions {
    data object Loading : IngredientOptions
    data class Loaded(val ingredients: List<PopularIngredient>) : IngredientOptions
    data object Failed : IngredientOptions
}
