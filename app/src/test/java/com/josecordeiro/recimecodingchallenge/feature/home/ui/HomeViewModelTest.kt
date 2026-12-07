package com.josecordeiro.recimecodingchallenge.feature.home.ui

import app.cash.turbine.test
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.testing.FakeRecipeRepository
import com.josecordeiro.recimecodingchallenge.testing.MainDispatcherRule
import com.josecordeiro.recimecodingchallenge.testing.recipe
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository()

    @Test
    fun `loads all recipes with an empty query`() = runTest {
        repository.searchResult = DomainResult.Success(listOf(recipe()))

        HomeViewModel(repository).uiState.test {
            assertEquals(HomeUiState.Success(listOf(recipe())), awaitItem())
            assertEquals(listOf(RecipeSearchQuery()), repository.searchedQueries)
        }
    }

    @Test
    fun `no recipes shows empty`() = runTest {
        repository.searchResult = DomainResult.Success(emptyList())

        HomeViewModel(repository).uiState.test {
            assertEquals(HomeUiState.Empty, awaitItem())
        }
    }

    @Test
    fun `failure shows the error`() = runTest {
        repository.searchResult = DomainResult.Failure(NetworkError.SERVER_ERROR)

        HomeViewModel(repository).uiState.test {
            assertEquals(HomeUiState.Error(NetworkError.SERVER_ERROR), awaitItem())
        }
    }

    @Test
    fun `retry loads again after an error`() = runTest {
        repository.searchResult = DomainResult.Failure(NetworkError.NO_INTERNET)
        val viewModel = HomeViewModel(repository)

        viewModel.uiState.test {
            assertEquals(HomeUiState.Error(NetworkError.NO_INTERNET), awaitItem())

            repository.searchResult = DomainResult.Success(listOf(recipe()))
            viewModel.onIntent(HomeIntent.Retry)

            assertEquals(HomeUiState.Loading, awaitItem())
            assertEquals(HomeUiState.Success(listOf(recipe())), awaitItem())
        }
    }
}
