package com.josecordeiro.recimecodingchallenge.feature.search.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IngredientSheet(
    sheet: FilterSheet.Ingredients,
    options: IngredientOptions,
    onIntent: (SearchIntent) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(SearchIntent.SheetDismissed) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        IngredientSheetContent(sheet = sheet, options = options, onIntent = onIntent)
    }
}

@Composable
private fun IngredientSheetContent(
    sheet: FilterSheet.Ingredients,
    options: IngredientOptions,
    onIntent: (SearchIntent) -> Unit
) {
    Column(
        modifier = Modifier.padding(start = Spacing.m, end = Spacing.m, bottom = Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        SheetTitle(text = stringResource(R.string.filter_ingredients_title))
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ingredientListHeight),
                contentAlignment = Alignment.Center
            ) {
                when (options) {
                    IngredientOptions.Loading -> CircularProgressIndicator()
                    IngredientOptions.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = stringResource(R.string.ingredients_load_error))
                        TextButton(onClick = { onIntent(SearchIntent.IngredientOptionsRetry) }) {
                            Text(stringResource(R.string.error_retry))
                        }
                    }
                    is IngredientOptions.Loaded -> IngredientList(
                        ingredients = options.ingredients,
                        sheet = sheet,
                        onIntent = onIntent
                    )
                }
            }
            HorizontalDivider()
        }
        SheetActions(
            canClear = sheet.included.isNotEmpty() || sheet.excluded.isNotEmpty(),
            onClear = { onIntent(SearchIntent.IngredientSelectionCleared) },
            onApply = { onIntent(SearchIntent.IngredientSelectionApplied) }
        )
    }
}

@Composable
private fun SheetActions(canClear: Boolean, onClear: () -> Unit, onApply: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
        OutlinedButton(onClick = onClear, enabled = canClear, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.ingredients_clear))
        }
        Button(onClick = onApply, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.ingredients_apply))
        }
    }
}

@Composable
private fun IngredientList(
    ingredients: List<PopularIngredient>,
    sheet: FilterSheet.Ingredients,
    onIntent: (SearchIntent) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items = ingredients, key = { it.name }) { ingredient ->
            IngredientRow(
                ingredient = ingredient,
                included = ingredient.name in sheet.included,
                excluded = ingredient.name in sheet.excluded,
                onIntent = onIntent
            )
        }
    }
}

@Composable
private fun IngredientRow(
    ingredient: PopularIngredient,
    included: Boolean,
    excluded: Boolean,
    onIntent: (SearchIntent) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        val displayName = ingredient.name.replaceFirstChar { it.uppercase() }
        IngredientAvatar(emoji = ingredient.emoji, included = included, excluded = excluded)
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                IngredientChoiceChip(
                    label = stringResource(R.string.ingredient_include),
                    description = stringResource(R.string.ingredient_include_description, displayName),
                    icon = R.drawable.ic_add,
                    selected = included,
                    selectedColor = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = { onIntent(SearchIntent.IngredientIncludeTapped(ingredient.name)) }
                )
                IngredientChoiceChip(
                    label = stringResource(R.string.ingredient_exclude),
                    description = stringResource(R.string.ingredient_exclude_description, displayName),
                    icon = R.drawable.ic_close,
                    selected = excluded,
                    selectedColor = MaterialTheme.colorScheme.errorContainer,
                    onClick = { onIntent(SearchIntent.IngredientExcludeTapped(ingredient.name)) }
                )
            }
        }
    }
}

@Composable
private fun IngredientAvatar(emoji: String, included: Boolean, excluded: Boolean) {
    val badge = when {
        included -> R.drawable.ic_add to MaterialTheme.colorScheme.tertiary
        excluded -> R.drawable.ic_close to MaterialTheme.colorScheme.error
        else -> null
    }
    Box {
        Surface(
            shape = CircleShape,
            color = when {
                included -> MaterialTheme.colorScheme.tertiaryContainer
                excluded -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier.size(Dimens.ingredientAvatar)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = emoji, fontSize = Dimens.ingredientEmoji)
            }
        }
        if (badge != null) {
            Surface(
                shape = CircleShape,
                color = badge.second,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(Dimens.ingredientBadge)
            ) {
                Icon(
                    painter = painterResource(badge.first),
                    contentDescription = null,
                    modifier = Modifier.padding(Dimens.badgeIconPadding)
                )
            }
        }
    }
}

@Composable
private fun IngredientChoiceChip(
    label: String,
    description: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.semantics { contentDescription = description },
        leadingIcon = {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
        },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = selectedColor)
    )
}

@Preview(showBackground = true)
@Composable
private fun IngredientSheetContentPreview() {
    ReciMeTheme {
        Surface {
            IngredientSheetContent(
                sheet = FilterSheet.Ingredients(included = setOf("egg"), excluded = setOf("cheese")),
                options = IngredientOptions.Loaded(
                    listOf(
                        PopularIngredient(name = "chicken", emoji = "🍗"),
                        PopularIngredient(name = "egg", emoji = "🥚"),
                        PopularIngredient(name = "garlic", emoji = "🧄"),
                        PopularIngredient(name = "cheese", emoji = "🧀")
                    )
                ),
                onIntent = {}
            )
        }
    }
}
