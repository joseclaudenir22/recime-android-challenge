package com.josecordeiro.recimecodingchallenge.feature.search.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.EmptyState
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.ErrorState
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.model.ServingsFilter
import com.josecordeiro.recimecodingchallenge.core.ui.LoadingRecipeGrid
import com.josecordeiro.recimecodingchallenge.core.ui.RecipeGrid
import com.josecordeiro.recimecodingchallenge.core.ui.toMessage

@Composable
fun SearchScreen(
    onRecipeClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreenContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onRecipeClick = onRecipeClick,
        onBack = onBack,
        modifier = modifier
    )
}

@Composable
fun SearchScreenContent(
    uiState: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onRecipeClick: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            SearchTopBar(
                text = uiState.query.text,
                onTextChange = { onIntent(SearchIntent.QueryTextChanged(it)) },
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.status !is SearchStatus.Idle) {
                ActiveFilterRow(query = uiState.query, onIntent = onIntent)
            }
            SearchStatusContent(
                uiState = uiState,
                onIntent = onIntent,
                onRecipeClick = onRecipeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
    when (val sheet = uiState.sheet) {
        FilterSheet.Servings -> ServingsSheet(
            selected = uiState.query.minServings,
            onSelect = { onIntent(SearchIntent.MinServingsSelected(it)) },
            onDismiss = { onIntent(SearchIntent.SheetDismissed) }
        )
        is FilterSheet.Ingredients -> IngredientSheet(
            sheet = sheet,
            options = uiState.ingredientOptions,
            onIntent = onIntent
        )
        null -> Unit
    }
}

@Composable
private fun SearchStatusContent(
    uiState: SearchUiState,
    onIntent: (SearchIntent) -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (val status = uiState.status) {
            SearchStatus.Idle -> SearchIdleContent(onIntent = onIntent)
            SearchStatus.Loading -> LoadingRecipeGrid(modifier = Modifier.fillMaxSize())
            is SearchStatus.Success -> RecipeGrid(
                recipes = status.recipes,
                onRecipeClick = onRecipeClick,
                modifier = Modifier.fillMaxSize()
            )
            SearchStatus.Empty -> EmptyState(
                title = stringResource(R.string.search_empty_title),
                message = stringResource(R.string.search_empty_message),
                actionLabel = if (uiState.query.hasFilters()) {
                    stringResource(R.string.search_empty_clear_filters)
                } else {
                    null
                },
                onAction = { onIntent(SearchIntent.FiltersCleared) }
            )
            is SearchStatus.Error -> {
                val message = status.error.toMessage()
                ErrorState(
                    title = stringResource(message.title),
                    message = stringResource(message.message),
                    onRetry = if (message.isRetryable) {
                        { onIntent(SearchIntent.Retry) }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchTopBar(text: String, onTextChange: (String) -> Unit, onBack: () -> Unit) {
    val keyboardController = LocalSoftwareKeyboardController.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(end = Spacing.m, top = Spacing.s, bottom = Spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.search_back_description)
            )
        }
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.search_field_placeholder)) },
            leadingIcon = { Icon(painter = painterResource(R.drawable.ic_search), contentDescription = null) },
            trailingIcon = {
                if (text.isNotEmpty()) {
                    IconButton(onClick = { onTextChange("") }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.search_clear_description)
                        )
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
        )
    }
}

@Composable
private fun ActiveFilterRow(query: RecipeSearchQuery, onIntent: (SearchIntent) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        FilterChip(
            selected = query.onlyVegetarian,
            onClick = { onIntent(SearchIntent.VegetarianToggled) },
            label = { Text(stringResource(R.string.search_filter_vegetarian_title)) }
        )
        SheetChip(
            label = servingsLabel(query.minServings, R.string.filter_servings_title),
            selected = query.minServings != ServingsFilter.ANY,
            onClick = { onIntent(SearchIntent.ServingsSheetOpened) }
        )
        val ingredientCount = query.includedIngredients.size + query.excludedIngredients.size
        SheetChip(
            label = countLabel(
                R.string.filter_ingredients_title,
                R.string.filter_ingredients_chip_count,
                ingredientCount
            ),
            selected = ingredientCount > 0,
            onClick = { onIntent(SearchIntent.IngredientSheetOpened) }
        )
    }
}

@Composable
private fun SheetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        trailingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
        }
    )
}

@Composable
private fun countLabel(@StringRes empty: Int, @StringRes withCount: Int, count: Int): String =
    if (count == 0) stringResource(empty) else stringResource(withCount, count)
