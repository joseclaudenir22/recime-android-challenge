package com.josecordeiro.recimecodingchallenge.feature.search.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.domain.model.ServingsFilter

@Composable
internal fun SearchIdleContent(onIntent: (SearchIntent) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.m)
            .wrapContentWidth()
            .widthIn(max = Dimens.compactContentMaxWidth),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Text(
            text = stringResource(R.string.search_explore_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() }
        )
        FilterTileGrid(onIntent = onIntent)
    }
}

@Composable
private fun FilterTileGrid(onIntent: (SearchIntent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        FilterTile(
            icon = R.drawable.ic_tune,
            title = stringResource(R.string.filter_ingredients_title),
            description = stringResource(R.string.filter_ingredients_description),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            onClick = { onIntent(SearchIntent.IngredientSheetOpened) },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            FilterTile(
                icon = R.drawable.ic_eco,
                title = stringResource(R.string.search_filter_vegetarian_title),
                description = stringResource(R.string.filter_vegetarian_description),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = { onIntent(SearchIntent.VegetarianToggled) },
                modifier = Modifier.weight(1f)
            )
            FilterTile(
                icon = R.drawable.ic_group,
                title = stringResource(R.string.filter_servings_title),
                description = stringResource(R.string.filter_servings_description),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                onClick = { onIntent(SearchIntent.ServingsSheetOpened) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FilterTile(
    @DrawableRes icon: Int,
    title: String,
    description: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxHeight(),
        shape = MaterialTheme.shapes.large,
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Icon(painter = painterResource(icon), contentDescription = null)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = Spacing.s)
            )
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun servingsLabel(servings: ServingsFilter, @StringRes anyLabel: Int): String = when (val min = servings.min) {
    null -> stringResource(anyLabel)
    else -> stringResource(R.string.filter_servings_min, min)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ServingsSheet(selected: ServingsFilter, onSelect: (ServingsFilter) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .padding(bottom = Spacing.l)
                .selectableGroup()
        ) {
            SheetTitle(text = stringResource(R.string.filter_servings_title))
            ServingsFilter.entries.forEach { servings ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = servings == selected,
                            onClick = { onSelect(servings) },
                            role = Role.RadioButton
                        )
                        .padding(horizontal = Spacing.m, vertical = Spacing.s),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.m)
                ) {
                    RadioButton(selected = servings == selected, onClick = null)
                    Text(
                        text = servingsLabel(servings, R.string.filter_servings_any),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
internal fun SheetTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = Spacing.s)
            .semantics { heading() }
    )
}

@Preview(showBackground = true)
@Composable
private fun FilterTileGridPreview() {
    ReciMeTheme {
        Surface {
            Box(modifier = Modifier.padding(Spacing.m)) {
                FilterTileGrid(onIntent = {})
            }
        }
    }
}
