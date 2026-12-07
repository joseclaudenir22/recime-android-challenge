package com.josecordeiro.recimecodingchallenge.feature.search.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.model.toggle
import com.josecordeiro.recimecodingchallenge.core.domain.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val SearchDebounce = 300.milliseconds
private const val STOP_TIMEOUT_MILLIS = 5_000L

internal const val QUERY_TEXT_KEY = "query_text"

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: RecipeRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val searchQuery = MutableStateFlow(RecipeSearchQuery(text = savedStateHandle[QUERY_TEXT_KEY] ?: ""))
    private val sheet = MutableStateFlow<FilterSheet?>(null)
    private val ingredientOptions = MutableStateFlow<IngredientOptions>(IngredientOptions.Loading)
    private val retries = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val searchStatus: StateFlow<SearchStatus> = merge(
        searchQuery
            .debounce { query -> if (query.isEmpty()) Duration.ZERO else SearchDebounce }
            .distinctUntilChanged(),
        retries.map { searchQuery.value }
    )
        .flatMapLatest { query -> search(query) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SearchStatus.Idle
        )

    val uiState: StateFlow<SearchUiState> = combine(
        searchQuery,
        searchStatus,
        sheet,
        ingredientOptions
    ) { query, status, sheet, options ->
        SearchUiState(query = query, status = status, sheet = sheet, ingredientOptions = options)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SearchUiState(query = searchQuery.value)
        )

    init {
        loadIngredientOptions()
    }

    fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryTextChanged -> {
                savedStateHandle[QUERY_TEXT_KEY] = intent.text
                searchQuery.update { it.copy(text = intent.text) }
            }
            SearchIntent.VegetarianToggled -> searchQuery.update { it.copy(onlyVegetarian = !it.onlyVegetarian) }
            SearchIntent.FiltersCleared -> searchQuery.update { RecipeSearchQuery(text = it.text) }
            SearchIntent.Retry -> retries.tryEmit(Unit)
            SearchIntent.ServingsSheetOpened -> sheet.value = FilterSheet.Servings
            is SearchIntent.MinServingsSelected -> {
                searchQuery.update { it.copy(minServings = intent.minServings) }
                sheet.value = null
            }

            SearchIntent.IngredientSheetOpened -> openIngredientSheet()
            is SearchIntent.IngredientIncludeTapped -> updateIngredientSheet {
                it.copy(included = it.included.toggle(intent.name), excluded = it.excluded - intent.name)
            }

            is SearchIntent.IngredientExcludeTapped -> updateIngredientSheet {
                it.copy(excluded = it.excluded.toggle(intent.name), included = it.included - intent.name)
            }

            SearchIntent.IngredientSelectionCleared -> updateIngredientSheet {
                it.copy(included = emptySet(), excluded = emptySet())
            }

            SearchIntent.IngredientSelectionApplied -> applyIngredientSelection()
            SearchIntent.IngredientOptionsRetry -> loadIngredientOptions()
            SearchIntent.SheetDismissed -> sheet.value = null
        }
    }

    private fun openIngredientSheet() {
        val query = searchQuery.value
        sheet.value = FilterSheet.Ingredients(
            included = query.includedIngredients,
            excluded = query.excludedIngredients
        )
        if (ingredientOptions.value is IngredientOptions.Failed) loadIngredientOptions()
    }

    private fun updateIngredientSheet(transform: (FilterSheet.Ingredients) -> FilterSheet.Ingredients) {
        sheet.update { current -> (current as? FilterSheet.Ingredients)?.let(transform) ?: current }
    }

    private fun applyIngredientSelection() {
        val current = sheet.value as? FilterSheet.Ingredients ?: return
        searchQuery.update { it.copy(includedIngredients = current.included, excludedIngredients = current.excluded) }
        sheet.value = null
    }

    private fun loadIngredientOptions() {
        ingredientOptions.value = IngredientOptions.Loading
        viewModelScope.launch {
            ingredientOptions.value = when (val result = repository.getPopularIngredients()) {
                is DomainResult.Success -> IngredientOptions.Loaded(result.data)
                is DomainResult.Failure -> IngredientOptions.Failed
            }
        }
    }

    private fun search(query: RecipeSearchQuery): Flow<SearchStatus> {
        if (query.isEmpty()) return flowOf(SearchStatus.Idle)
        return flow {
            emit(SearchStatus.Loading)
            emit(repository.search(query).toSearchStatus())
        }
    }
}

private fun DomainResult<List<Recipe>, NetworkError>.toSearchStatus(): SearchStatus = when (this) {
    is DomainResult.Success -> if (data.isEmpty()) SearchStatus.Empty else SearchStatus.Success(data)
    is DomainResult.Failure -> SearchStatus.Error(error)
}
