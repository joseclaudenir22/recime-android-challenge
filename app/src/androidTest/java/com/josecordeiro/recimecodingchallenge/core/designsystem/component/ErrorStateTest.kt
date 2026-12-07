package com.josecordeiro.recimecodingchallenge.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.designsystem.theme.ReciMeTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ErrorStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val retryLabel =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.error_retry)

    @Test
    fun hidesRetryWhenOnRetryIsNull() {
        composeRule.setContent {
            ReciMeTheme { ErrorState(title = "No connection", message = "Try again later.") }
        }

        composeRule.onNodeWithText("No connection").assertIsDisplayed()
        composeRule.onNodeWithText(retryLabel).assertDoesNotExist()
    }

    @Test
    fun retryClickCallsOnRetry() {
        var retried = false
        composeRule.setContent {
            ReciMeTheme {
                ErrorState(
                    title = "No connection",
                    message = "Try again later.",
                    onRetry = { retried = true }
                )
            }
        }

        composeRule.onNodeWithText(retryLabel).performClick()

        assertTrue(retried)
    }
}
