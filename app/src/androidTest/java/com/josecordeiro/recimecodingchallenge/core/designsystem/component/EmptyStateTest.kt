package com.josecordeiro.recimecodingchallenge.core.designsystem.component

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EmptyStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun actionClickCallsOnAction() {
        var cleared = false
        composeRule.setContent {
            ReciMeTheme {
                EmptyState(
                    title = "No recipes match",
                    message = "Nothing with these filters.",
                    actionLabel = "Clear filters",
                    onAction = { cleared = true }
                )
            }
        }

        composeRule.onNodeWithText("Clear filters").performClick()

        assertTrue(cleared)
    }
}
