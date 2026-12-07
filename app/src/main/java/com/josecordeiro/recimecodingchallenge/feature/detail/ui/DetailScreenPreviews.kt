package com.josecordeiro.recimecodingchallenge.feature.detail.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.DietaryAttribute
import com.josecordeiro.recimecodingchallenge.core.domain.model.Ingredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

private val previewRecipe = Recipe(
    id = "1",
    title = "Shakshuka",
    description = "Eggs gently poached in a spiced tomato and pepper sauce.",
    imageUrl = "",
    servings = 4,
    dietaryAttributes = listOf(DietaryAttribute.Vegetarian, DietaryAttribute.GlutenFree),
    ingredients = listOf(
        Ingredient(name = "egg", quantity = 4.0, unit = null),
        Ingredient(name = "canned tomatoes", quantity = 400.0, unit = "g"),
        Ingredient(name = "paprika", quantity = 1.5, unit = "tsp"),
        Ingredient(name = "salt", quantity = null, unit = null)
    ),
    instructions = listOf(
        "Soften the onion and pepper in olive oil.",
        "Add the tomatoes and spices and simmer for 10 minutes.",
        "Crack in the eggs, cover and cook until set."
    ),
    author = "Leila Haddad",
    rating = 4.8,
    saves = 1250
)

private class DetailUiStatePreviewProvider : PreviewParameterProvider<DetailUiState> {
    override val values = sequenceOf(
        DetailUiState.Success(previewRecipe),
        DetailUiState.Loading,
        DetailUiState.Error(NetworkError.NOT_FOUND),
        DetailUiState.Error(NetworkError.NO_INTERNET)
    )
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview(@PreviewParameter(DetailUiStatePreviewProvider::class) uiState: DetailUiState) {
    ReciMeTheme {
        DetailScreenContent(uiState = uiState, onIntent = {}, onBack = {})
    }
}

@Preview(showBackground = true, device = Devices.TABLET)
@Composable
private fun DetailTabletPreview() {
    ReciMeTheme {
        DetailScreenContent(uiState = DetailUiState.Success(previewRecipe), onIntent = {}, onBack = {})
    }
}
