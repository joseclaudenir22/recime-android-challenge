package com.josecordeiro.recimecodingchallenge.core.data.remote.mock

data class SearchQuery(
    val text: String = "",
    val onlyVegetarian: Boolean = false,
    val minServings: Int? = null,
    val includedIngredients: Set<String> = emptySet(),
    val excludedIngredients: Set<String> = emptySet()
)
