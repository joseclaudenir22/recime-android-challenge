package com.josecordeiro.recimecodingchallenge.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.ui.previewRecipes

private class HomeUiStatePreviewProvider : PreviewParameterProvider<HomeUiState> {
    override val values = sequenceOf(
        HomeUiState.Loading,
        HomeUiState.Success(previewRecipes),
        HomeUiState.Empty,
        HomeUiState.Error(NetworkError.NO_INTERNET),
        HomeUiState.Error(NetworkError.SERIALIZATION)
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview(@PreviewParameter(HomeUiStatePreviewProvider::class) uiState: HomeUiState) {
    ReciMeTheme {
        HomeScreenContent(uiState = uiState, intent = {}, onSearchClick = {}, onRecipeClick = {})
    }
}

@Preview(showBackground = true, device = Devices.TABLET)
@Composable
private fun HomeTabletPreview(@PreviewParameter(HomeUiStatePreviewProvider::class) uiState: HomeUiState) {
    ReciMeTheme {
        HomeScreenContent(
            uiState = uiState,
            intent = {},
            onSearchClick = {},
            onRecipeClick = {}
        )
    }
}
