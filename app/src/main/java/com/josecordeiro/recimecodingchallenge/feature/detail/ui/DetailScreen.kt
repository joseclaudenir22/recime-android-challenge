package com.josecordeiro.recimecodingchallenge.feature.detail.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.ErrorState
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe
import com.josecordeiro.recimecodingchallenge.core.ui.toMessage

@Composable
fun DetailScreen(onBack: () -> Unit, modifier: Modifier = Modifier, viewModel: DetailViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DetailScreenContent(uiState = uiState, onIntent = viewModel::onIntent, onBack = onBack, modifier = modifier)
}

@Composable
fun DetailScreenContent(
    uiState: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        when (uiState) {
            DetailUiState.Loading -> {
                val description = stringResource(R.string.detail_loading_description)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .semantics { contentDescription = description }
                )
            }
            is DetailUiState.Success -> RecipeDetail(recipe = uiState.recipe)
            is DetailUiState.Error -> DetailError(
                error = uiState.error,
                onRetry = { onIntent(DetailIntent.Retry) },
                modifier = Modifier.align(Alignment.Center)
            )
        }
        BackButton(onClick = onBack, modifier = Modifier.padding(Spacing.s))
    }
}

@Composable
private fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = Dimens.elevationSmall
    ) {
        IconButton(onClick = onClick) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.detail_back_description)
            )
        }
    }
}

@Composable
private fun DetailError(error: NetworkError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    if (error == NetworkError.NOT_FOUND) {
        ErrorState(
            title = stringResource(R.string.detail_not_found_title),
            message = stringResource(R.string.detail_not_found_message),
            modifier = modifier
        )
    } else {
        val message = error.toMessage()
        ErrorState(
            title = stringResource(message.title),
            message = stringResource(message.message),
            modifier = modifier,
            onRetry = if (message.isRetryable) onRetry else null
        )
    }
}

@Composable
private fun RecipeDetail(recipe: Recipe) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = recipe.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.heroHeight)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        )
        Surface(
            modifier = Modifier
                .widthIn(max = Dimens.contentMaxWidth)
                .fillMaxWidth()
                .offset(y = -Dimens.sheetOverlap),
            shape = RoundedCornerShape(topStart = Dimens.sheetOverlap, topEnd = Dimens.sheetOverlap),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = Spacing.m, vertical = Spacing.l)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(Spacing.l)
            ) {
                RecipeHeader(recipe = recipe)
                StatRow(recipe = recipe)
                Text(text = recipe.description, style = MaterialTheme.typography.bodyLarge)
                IngredientsSection(ingredients = recipe.ingredients)
                InstructionsSection(instructions = recipe.instructions)
            }
        }
    }
}
