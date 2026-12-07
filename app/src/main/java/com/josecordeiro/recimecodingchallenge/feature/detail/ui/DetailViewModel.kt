package com.josecordeiro.recimecodingchallenge.feature.detail.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.repository.RecipeRepository
import com.josecordeiro.recimecodingchallenge.navigation.detailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: RecipeRepository
) : ViewModel() {

    private val recipeId = savedStateHandle.detailRoute().recipeId

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadRecipe()
    }

    fun onIntent(intent: DetailIntent) {
        when (intent) {
            DetailIntent.Retry -> if (_uiState.value !is DetailUiState.Loading) loadRecipe()
        }
    }

    private fun loadRecipe() {
        _uiState.value = DetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getRecipe(recipeId)) {
                is DomainResult.Success -> DetailUiState.Success(result.data)
                is DomainResult.Failure -> DetailUiState.Error(result.error)
            }
        }
    }
}
