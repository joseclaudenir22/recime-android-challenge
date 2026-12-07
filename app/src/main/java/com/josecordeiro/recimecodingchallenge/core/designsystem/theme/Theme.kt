package com.josecordeiro.recimecodingchallenge.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun ReciMeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = ReciMeTypography,
        shapes = ReciMeShapes,
        content = content
    )
}
