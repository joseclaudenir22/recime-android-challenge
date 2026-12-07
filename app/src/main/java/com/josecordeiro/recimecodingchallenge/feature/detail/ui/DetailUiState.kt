package com.josecordeiro.recimecodingchallenge.feature.detail.ui

import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

sealed interface DetailUiState {
    data object Loading : DetailUiState

    data class Success(val recipe: Recipe) : DetailUiState

    data class Error(val error: NetworkError) : DetailUiState
}
