package com.josecordeiro.recimecodingchallenge.feature.home.ui

import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(val recipes: List<Recipe>) : HomeUiState

    data object Empty : HomeUiState

    data class Error(val error: NetworkError) : HomeUiState
}
