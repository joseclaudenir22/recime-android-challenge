package com.josecordeiro.recimecodingchallenge.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Dimens
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.Spacing

@Composable
fun RecipeCardPlaceholder(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val lineShape = MaterialTheme.shapes.extraSmall
    ElevatedCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(RECIPE_CARD_IMAGE_RATIO)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        )
        Column(
            modifier = Modifier.padding(start = Spacing.m, end = Spacing.m, top = Spacing.s, bottom = Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.skeletonLineHeight)
                    .background(color = lineColor, shape = lineShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(Dimens.skeletonLineHeight)
                    .background(color = lineColor, shape = lineShape)
            )
            Box(
                modifier = Modifier
                    .width(Dimens.skeletonCaptionWidth)
                    .height(Dimens.skeletonCaptionHeight)
                    .background(color = lineColor, shape = lineShape)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RecipeCardPlaceholderPreview() {
    ReciMeTheme {
        Surface {
            RecipeCardPlaceholder(modifier = Modifier.width(171.dp).padding(Spacing.s))
        }
    }
}
