package com.josecordeiro.recimecodingchallenge.feature.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: RecipeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadRecipes()
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.Retry -> if (_uiState.value !is HomeUiState.Loading) loadRecipes()
        }
    }

    private fun loadRecipes() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            val result = repository.search(RecipeSearchQuery())
            _uiState.value = when (result) {
                is DomainResult.Success ->
                    if (result.data.isEmpty()) HomeUiState.Empty else HomeUiState.Success(result.data)

                is DomainResult.Failure -> HomeUiState.Error(result.error)
            }
        }
    }
}
