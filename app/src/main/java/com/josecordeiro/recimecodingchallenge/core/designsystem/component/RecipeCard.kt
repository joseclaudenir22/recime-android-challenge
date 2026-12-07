package com.josecordeiro.recimecodingchallenge.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing

internal const val RECIPE_CARD_IMAGE_RATIO = 1f

@Composable
fun RecipeCard(
    title: String,
    imageUrl: String,
    servings: Int,
    rating: Double,
    isVegetarian: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(RECIPE_CARD_IMAGE_RATIO)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            if (isVegetarian) {
                VegetarianBadge(modifier = Modifier.align(Alignment.TopStart).padding(Spacing.s))
            }
            RatingBadge(rating = rating, modifier = Modifier.align(Alignment.BottomEnd).padding(Spacing.s))
        }
        Column(
            modifier = Modifier.padding(start = Spacing.m, end = Spacing.m, top = Spacing.s, bottom = Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pluralStringResource(R.plurals.recipe_card_servings, servings, servings),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VegetarianBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Row(
            modifier = Modifier.height(Dimens.badgeHeight).padding(start = Dimens.badgeStartPadding, end = Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_eco),
                contentDescription = null,
                modifier = Modifier.size(Dimens.iconSmall)
            )
            Text(text = stringResource(R.string.recipe_card_vegetarian), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.recipe_card_rating_description, rating)
    Surface(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier.height(Dimens.badgeHeight).padding(start = Dimens.badgeStartPadding, end = Spacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(Dimens.iconSmall)
            )
            Text(
                text = stringResource(R.string.recipe_card_rating, rating),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeCardPreview() {
    ReciMeTheme {
        Surface {
            RecipeCard(
                title = "Shakshuka",
                imageUrl = "",
                servings = 4,
                rating = 4.8,
                isVegetarian = true,
                onClick = {},
                modifier = Modifier.width(171.dp).padding(Spacing.s)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeCardLongTitlePreview() {
    ReciMeTheme {
        Surface {
            RecipeCard(
                title = "Slow-cooked beef ragù with pappardelle and parmesan",
                imageUrl = "",
                servings = 1,
                rating = 4.2,
                isVegetarian = false,
                onClick = {},
                modifier = Modifier.width(171.dp).padding(Spacing.s)
            )
        }
    }
}
