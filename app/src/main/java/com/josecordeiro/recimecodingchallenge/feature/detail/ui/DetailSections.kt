package com.josecordeiro.recimecodingchallenge.feature.detail.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing
import com.josecordeiro.recimecodingchallenge.core.domain.model.DietaryAttribute
import com.josecordeiro.recimecodingchallenge.core.domain.model.Ingredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

private const val META_SEPARATOR = " · "
private const val QUANTITY_SEPARATOR = " "

@Composable
internal fun RecipeHeader(recipe: Recipe) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Text(
            text = recipe.title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = listOf(
                stringResource(R.string.detail_by_author, recipe.author),
                stringResource(R.string.detail_rating, recipe.rating),
                pluralStringResource(R.plurals.detail_saves, recipe.saves, recipe.saves)
            ).joinToString(META_SEPARATOR),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (recipe.dietaryAttributes.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                recipe.dietaryAttributes.forEach { DietBadge(label = dietLabel(it)) }
            }
        }
    }
}

@Composable
private fun dietLabel(attribute: DietaryAttribute): String = when (attribute) {
    DietaryAttribute.Vegetarian -> stringResource(R.string.diet_vegetarian)
    DietaryAttribute.Vegan -> stringResource(R.string.diet_vegan)
    DietaryAttribute.GlutenFree -> stringResource(R.string.diet_gluten_free)
    DietaryAttribute.DairyFree -> stringResource(R.string.diet_dairy_free)
    is DietaryAttribute.Unknown -> attribute.raw.replaceFirstChar { it.uppercase() }
}

@Composable
private fun DietBadge(label: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.xs)
        )
    }
}

@Composable
internal fun StatRow(recipe: Recipe) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        StatTile(
            value = recipe.servings,
            label = pluralStringResource(R.plurals.detail_stat_servings, recipe.servings),
            modifier = Modifier.weight(1f)
        )
        StatTile(
            value = recipe.ingredients.size,
            label = pluralStringResource(R.plurals.detail_stat_ingredients, recipe.ingredients.size),
            modifier = Modifier.weight(1f)
        )
        StatTile(
            value = recipe.instructions.size,
            label = pluralStringResource(R.plurals.detail_stat_steps, recipe.instructions.size),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatTile(value: Int, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(vertical = Spacing.m),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value.toString(), style = MaterialTheme.typography.titleLarge)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() }
    )
}

@Composable
internal fun IngredientsSection(ingredients: List<Ingredient>) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        SectionTitle(text = stringResource(R.string.detail_ingredients_title))
        ingredients.forEachIndexed { index, ingredient ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(Spacing.m)
            ) {
                Text(
                    text = ingredient.name.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                ingredient.quantityLabel()?.let { quantity ->
                    Text(
                        text = quantity,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
internal fun InstructionsSection(instructions: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        SectionTitle(text = stringResource(R.string.detail_instructions_title))
        instructions.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(Dimens.stepNumber)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = (index + 1).toString(), style = MaterialTheme.typography.labelLarge)
                    }
                }
                Text(text = step, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        }
    }
}

private fun Ingredient.quantityLabel(): String? {
    val amount = quantity?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
    return listOfNotNull(amount, unit).joinToString(QUANTITY_SEPARATOR).ifEmpty { null }
}
