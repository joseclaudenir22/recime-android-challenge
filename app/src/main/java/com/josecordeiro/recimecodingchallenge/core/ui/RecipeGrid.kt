package com.josecordeiro.recimecodingchallenge.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.RecipeCard
import com.josecordeiro.recimecodingchallenge.core.designsystem.component.RecipeCardPlaceholder
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

private const val PLACEHOLDER_COUNT = 6

@Composable
fun RecipeGrid(recipes: List<Recipe>, onRecipeClick: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(Dimens.recipeCardMinWidth),
        modifier = modifier,
        contentPadding = PaddingValues(Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        items(items = recipes, key = { it.id }) { recipe ->
            RecipeCard(
                title = recipe.title,
                imageUrl = recipe.imageUrl,
                servings = recipe.servings,
                rating = recipe.rating,
                isVegetarian = recipe.isVegetarian,
                onClick = { onRecipeClick(recipe.id) }
            )
        }
    }
}

@Composable
fun LoadingRecipeGrid(modifier: Modifier = Modifier) {
    val loadingDescription = stringResource(R.string.recipes_loading_description)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(Dimens.recipeCardMinWidth),
        modifier = modifier.clearAndSetSemantics { contentDescription = loadingDescription },
        contentPadding = PaddingValues(Spacing.m),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
        userScrollEnabled = false
    ) {
        items(count = PLACEHOLDER_COUNT) { RecipeCardPlaceholder() }
    }
}
