package com.josecordeiro.recimecodingchallenge.feature.search.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.model.ServingsFilter
import com.josecordeiro.recimecodingchallenge.testing.FakeRecipeRepository
import com.josecordeiro.recimecodingchallenge.testing.MainDispatcherRule
import com.josecordeiro.recimecodingchallenge.testing.recipe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository()
    private val viewModel by lazy { SearchViewModel(repository, SavedStateHandle()) }

    @Test
    fun `screen opens idle without searching`() = runTest {
        viewModel.uiState.test {
            advanceTimeBy(1.seconds)

            assertEquals(SearchStatus.Idle, expectMostRecentItem().status)
            assertTrue(repository.searchedQueries.isEmpty())
        }
    }

    @Test
    fun `typing updates the text immediately`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("sou"))

            assertEquals("sou", expectMostRecentItem().query.text)
        }
    }

    @Test
    fun `fast typing searches once after the debounce`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("s"))
            advanceTimeBy(100.milliseconds)
            viewModel.onIntent(SearchIntent.QueryTextChanged("so"))
            advanceTimeBy(100.milliseconds)
            viewModel.onIntent(SearchIntent.QueryTextChanged("soup"))
            advanceTimeBy(SearchDebounce - 1.milliseconds)

            assertTrue(repository.searchedQueries.isEmpty())

            advanceTimeBy(2.milliseconds)

            assertEquals(listOf(RecipeSearchQuery(text = "soup")), repository.searchedQueries)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `new text cancels the search in flight`() = runTest {
        repository.searchDelay = 1.seconds
        repository.searchResult = DomainResult.Success(listOf(recipe(title = "Chicken curry")))

        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("soup"))
            advanceTimeBy(SearchDebounce + 1.milliseconds)
            viewModel.onIntent(SearchIntent.QueryTextChanged("chicken"))
            advanceTimeBy(SearchDebounce + 2.seconds)

            assertEquals(2, repository.searchedQueries.size)
            assertEquals(listOf(RecipeSearchQuery(text = "chicken")), repository.completedQueries)
            assertEquals(
                SearchStatus.Success(listOf(recipe(title = "Chicken curry"))),
                expectMostRecentItem().status
            )
        }
    }

    @Test
    fun `search shows loading while waiting for results`() = runTest {
        repository.searchDelay = 1.seconds

        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("soup"))
            advanceTimeBy(SearchDebounce + 1.milliseconds)

            assertEquals(SearchStatus.Loading, expectMostRecentItem().status)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `no results shows empty`() = runTest {
        repository.searchResult = DomainResult.Success(emptyList())

        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("pizza"))
            advanceTimeBy(SearchDebounce + 1.milliseconds)

            assertEquals(SearchStatus.Empty, expectMostRecentItem().status)
        }
    }

    @Test
    fun `clearing the text goes back to idle without searching again`() = runTest {
        repository.searchResult = DomainResult.Success(listOf(recipe()))

        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("soup"))
            advanceTimeBy(SearchDebounce + 1.milliseconds)
            viewModel.onIntent(SearchIntent.QueryTextChanged(""))
            runCurrent()

            assertEquals(SearchStatus.Idle, expectMostRecentItem().status)
            assertEquals(1, repository.searchedQueries.size)
        }
    }

    @Test
    fun `retry repeats the same search after an error`() = runTest {
        repository.searchResult = DomainResult.Failure(NetworkError.NO_INTERNET)

        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("soup"))
            advanceTimeBy(SearchDebounce + 1.milliseconds)
            assertEquals(SearchStatus.Error(NetworkError.NO_INTERNET), expectMostRecentItem().status)

            repository.searchResult = DomainResult.Success(listOf(recipe()))
            viewModel.onIntent(SearchIntent.Retry)
            runCurrent()

            assertEquals(SearchStatus.Success(listOf(recipe())), expectMostRecentItem().status)
            assertEquals(List(2) { RecipeSearchQuery(text = "soup") }, repository.searchedQueries)
        }
    }

    @Test
    fun `quick filter searches without text`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.VegetarianToggled)
            advanceTimeBy(SearchDebounce + 1.milliseconds)

            assertEquals(listOf(RecipeSearchQuery(onlyVegetarian = true)), repository.searchedQueries)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearing filters keeps the text`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.QueryTextChanged("soup"))
            viewModel.onIntent(SearchIntent.VegetarianToggled)
            viewModel.onIntent(SearchIntent.MinServingsSelected(ServingsFilter.FOUR_PLUS))
            viewModel.onIntent(SearchIntent.FiltersCleared)

            assertEquals(RecipeSearchQuery(text = "soup"), expectMostRecentItem().query)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `popular ingredients are loaded for the sheet`() = runTest {
        viewModel.uiState.test {
            assertEquals(
                IngredientOptions.Loaded(listOf(PopularIngredient(name = "egg", emoji = "🥚"))),
                expectMostRecentItem().ingredientOptions
            )
        }
    }

    @Test
    fun `ingredient sheet edits a selection without searching`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)
            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))
            viewModel.onIntent(SearchIntent.IngredientExcludeTapped("milk"))
            advanceTimeBy(1.seconds)

            val state = expectMostRecentItem()
            assertEquals(ingredientSheet(included = setOf("egg"), excluded = setOf("milk")), state.sheet)
            assertEquals(RecipeSearchQuery(), state.query)
            assertTrue(repository.searchedQueries.isEmpty())
        }
    }

    @Test
    fun `tapping the active choice again clears the ingredient`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)
            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))
            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))

            assertEquals(ingredientSheet(), expectMostRecentItem().sheet)
        }
    }

    @Test
    fun `an ingredient is never both included and excluded`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)
            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))
            viewModel.onIntent(SearchIntent.IngredientExcludeTapped("egg"))

            assertEquals(ingredientSheet(excluded = setOf("egg")), expectMostRecentItem().sheet)

            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))

            assertEquals(ingredientSheet(included = setOf("egg")), expectMostRecentItem().sheet)
        }
    }

    @Test
    fun `applying the selection searches and closes the sheet`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)
            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))
            viewModel.onIntent(SearchIntent.IngredientExcludeTapped("milk"))
            viewModel.onIntent(SearchIntent.IngredientSelectionApplied)
            advanceTimeBy(SearchDebounce + 1.milliseconds)

            assertEquals(null, expectMostRecentItem().sheet)
            assertEquals(
                listOf(RecipeSearchQuery(includedIngredients = setOf("egg"), excludedIngredients = setOf("milk"))),
                repository.searchedQueries
            )
        }
    }

    @Test
    fun `reopening the sheet starts from the applied ingredients`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)
            viewModel.onIntent(SearchIntent.IngredientExcludeTapped("egg"))
            viewModel.onIntent(SearchIntent.IngredientSelectionApplied)
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)

            assertEquals(ingredientSheet(excluded = setOf("egg")), expectMostRecentItem().sheet)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dismissing the ingredient sheet discards the selection`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)
            viewModel.onIntent(SearchIntent.IngredientIncludeTapped("egg"))
            viewModel.onIntent(SearchIntent.SheetDismissed)

            val state = expectMostRecentItem()
            assertEquals(null, state.sheet)
            assertEquals(RecipeSearchQuery(), state.query)
        }
    }

    @Test
    fun `choosing servings applies it and closes the sheet`() = runTest {
        viewModel.uiState.test {
            viewModel.onIntent(SearchIntent.ServingsSheetOpened)
            viewModel.onIntent(SearchIntent.MinServingsSelected(ServingsFilter.SIX_PLUS))
            advanceTimeBy(SearchDebounce + 1.milliseconds)

            assertEquals(null, expectMostRecentItem().sheet)
            assertEquals(listOf(RecipeSearchQuery(minServings = ServingsFilter.SIX_PLUS)), repository.searchedQueries)
        }
    }

    @Test
    fun `failed ingredient list is reloaded when the sheet opens`() = runTest {
        repository.popularIngredientsResult = DomainResult.Failure(NetworkError.NO_INTERNET)

        viewModel.uiState.test {
            assertEquals(IngredientOptions.Failed, expectMostRecentItem().ingredientOptions)

            repository.popularIngredientsResult = DomainResult.Success(emptyList())
            viewModel.onIntent(SearchIntent.IngredientSheetOpened)

            assertEquals(IngredientOptions.Loaded(emptyList()), expectMostRecentItem().ingredientOptions)
        }
    }

    @Test
    fun `restores the query text after process death`() = runTest {
        val restored = SearchViewModel(repository, SavedStateHandle(mapOf(QUERY_TEXT_KEY to "pasta")))

        restored.uiState.test {
            assertEquals("pasta", awaitItem().query.text)
        }
    }

    private fun ingredientSheet(included: Set<String> = emptySet(), excluded: Set<String> = emptySet()) =
        FilterSheet.Ingredients(included = included, excluded = excluded)
}
