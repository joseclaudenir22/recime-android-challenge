package com.josecordeiro.recimecodingchallenge.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.model.ServingsFilter
import com.josecordeiro.recimecodingchallenge.core.ui.previewRecipes

private class SearchUiStatePreviewProvider : PreviewParameterProvider<SearchUiState> {
    override val values = sequenceOf(
        SearchUiState(),
        SearchUiState(query = RecipeSearchQuery(text = "soup"), status = SearchStatus.Loading),
        SearchUiState(
            query = RecipeSearchQuery(text = "soup", onlyVegetarian = true, includedIngredients = setOf("tomato")),
            status = SearchStatus.Success(previewRecipes)
        ),
        SearchUiState(
            query = RecipeSearchQuery(text = "pizza", minServings = ServingsFilter.FOUR_PLUS),
            status = SearchStatus.Empty
        ),
        SearchUiState(
            query = RecipeSearchQuery(text = "soup"),
            status = SearchStatus.Error(NetworkError.NO_INTERNET)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview(@PreviewParameter(SearchUiStatePreviewProvider::class) uiState: SearchUiState) {
    ReciMeTheme {
        SearchScreenContent(uiState = uiState, onIntent = {}, onRecipeClick = {}, onBack = {})
    }
}

@Preview(showBackground = true, device = Devices.TABLET)
@Composable
private fun SearchTabletPreview(
    @PreviewParameter(provider = SearchUiStatePreviewProvider::class) uiState: SearchUiState
) {
    ReciMeTheme {
        SearchScreenContent(
            uiState = uiState,
            onIntent = {},
            onRecipeClick = {},
            onBack = {}
        )
    }
}
