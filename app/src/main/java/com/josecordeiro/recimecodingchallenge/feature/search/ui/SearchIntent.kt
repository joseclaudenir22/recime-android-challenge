package com.josecordeiro.recimecodingchallenge.feature.search.ui

import com.josecordeiro.recimecodingchallenge.core.domain.model.ServingsFilter

sealed interface SearchIntent {
    data class QueryTextChanged(val text: String) : SearchIntent
    data object VegetarianToggled : SearchIntent
    data object FiltersCleared : SearchIntent
    data object Retry : SearchIntent

    data object ServingsSheetOpened : SearchIntent
    data class MinServingsSelected(val minServings: ServingsFilter) : SearchIntent

    data object IngredientSheetOpened : SearchIntent
    data class IngredientIncludeTapped(val name: String) : SearchIntent
    data class IngredientExcludeTapped(val name: String) : SearchIntent
    data object IngredientSelectionCleared : SearchIntent
    data object IngredientSelectionApplied : SearchIntent
    data object IngredientOptionsRetry : SearchIntent

    data object SheetDismissed : SearchIntent
}
