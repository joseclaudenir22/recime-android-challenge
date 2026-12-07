package com.josecordeiro.recimecodingchallenge.feature.detail.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.navigation.DetailRoute
import com.josecordeiro.recimecodingchallenge.testing.FakeRecipeRepository
import com.josecordeiro.recimecodingchallenge.testing.MainDispatcherRule
import com.josecordeiro.recimecodingchallenge.testing.recipe
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository()

    private fun createViewModel() =
        DetailViewModel(SavedStateHandle(mapOf(DetailRoute::recipeId.name to "r-042")), repository)

    @Test
    fun `loads the recipe from the route id`() = runTest {
        repository.recipeResult = DomainResult.Success(recipe(id = "r-042"))

        createViewModel().uiState.test {
            assertEquals(DetailUiState.Success(recipe(id = "r-042")), awaitItem())
            assertEquals(listOf("r-042"), repository.requestedRecipeIds)
        }
    }

    @Test
    fun `unknown id shows not found`() = runTest {
        repository.recipeResult = DomainResult.Failure(NetworkError.NOT_FOUND)

        createViewModel().uiState.test {
            assertEquals(DetailUiState.Error(NetworkError.NOT_FOUND), awaitItem())
        }
    }

    @Test
    fun `retry loads the recipe again`() = runTest {
        repository.recipeResult = DomainResult.Failure(NetworkError.NO_INTERNET)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(DetailUiState.Error(NetworkError.NO_INTERNET), awaitItem())

            repository.recipeResult = DomainResult.Success(recipe())
            viewModel.onIntent(DetailIntent.Retry)

            assertEquals(DetailUiState.Loading, awaitItem())
            assertEquals(DetailUiState.Success(recipe()), awaitItem())
            assertEquals(2, repository.requestedRecipeIds.size)
        }
    }
}
