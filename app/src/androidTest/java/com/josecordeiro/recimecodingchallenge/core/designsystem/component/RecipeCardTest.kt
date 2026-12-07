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

class RecipeCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val vegetarianLabel =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.recipe_card_vegetarian)

    @Test
    fun showsTitleAndVegetarianBadgeWhenVegetarian() {
        setRecipeCard(isVegetarian = true)

        composeRule.onNodeWithText("Shakshuka").assertIsDisplayed()
        composeRule.onNodeWithText(vegetarianLabel).assertIsDisplayed()
    }

    @Test
    fun hidesVegetarianBadgeWhenNotVegetarian() {
        setRecipeCard(isVegetarian = false)

        composeRule.onNodeWithText(vegetarianLabel).assertDoesNotExist()
    }

    @Test
    fun clickCallsOnClick() {
        var clicked = false
        setRecipeCard(onClick = { clicked = true })

        composeRule.onNodeWithText("Shakshuka").performClick()

        assertTrue(clicked)
    }

    private fun setRecipeCard(isVegetarian: Boolean = false, onClick: () -> Unit = {}) {
        composeRule.setContent {
            ReciMeTheme {
                RecipeCard(
                    title = "Shakshuka",
                    imageUrl = "",
                    servings = 4,
                    rating = 4.8,
                    isVegetarian = isVegetarian,
                    onClick = onClick
                )
            }
        }
    }
}
