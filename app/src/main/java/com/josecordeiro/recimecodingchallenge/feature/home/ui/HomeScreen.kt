package com.josecordeiro.recimecodingchallenge.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.EmptyState
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.ErrorState
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.ui.LoadingRecipeGrid
import com.josecordeiro.recimecodingchallenge.core.ui.RecipeGrid
import com.josecordeiro.recimecodingchallenge.core.ui.toMessage

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        uiState = uiState,
        intent = viewModel::onIntent,
        onSearchClick = onSearchClick,
        onRecipeClick = onRecipeClick,
        modifier = modifier
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    intent: (HomeIntent) -> Unit,
    onSearchClick: () -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { HomeTopBar(onSearchClick = onSearchClick) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (uiState) {
                HomeUiState.Loading -> LoadingRecipeGrid(modifier = Modifier.fillMaxSize())
                is HomeUiState.Success -> RecipeGrid(
                    recipes = uiState.recipes,
                    onRecipeClick = onRecipeClick,
                    modifier = Modifier.fillMaxSize()
                )
                HomeUiState.Empty -> EmptyState(
                    title = stringResource(R.string.home_empty_title),
                    message = stringResource(R.string.home_empty_message)
                )
                is HomeUiState.Error -> {
                    val message = uiState.error.toMessage()
                    ErrorState(
                        title = stringResource(message.title),
                        message = stringResource(message.message),
                        onRetry = if (message.isRetryable) {
                            { intent(HomeIntent.Retry) }
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(onSearchClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = Spacing.m, bottom = Spacing.s),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .padding(horizontal = Spacing.m)
                .semantics { heading() }
        )
        SearchField(
            onClick = onSearchClick,
            modifier = Modifier.padding(horizontal = Spacing.m)
        )
    }
}

@Composable
private fun SearchField(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.search_field_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
