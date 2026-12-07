package com.josecordeiro.recimecodingchallenge.core.ui

import com.josecordeiro.recimecodingchallenge.core.domain.model.DietaryAttribute
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

internal val previewRecipes = listOf(
    previewRecipe(id = "1", title = "Shakshuka", servings = 4, rating = 4.8, isVegetarian = true),
    previewRecipe(id = "2", title = "Chicken tikka masala", servings = 6, rating = 4.6, isVegetarian = false),
    previewRecipe(id = "3", title = "Tomato basil soup", servings = 2, rating = 4.3, isVegetarian = true),
    previewRecipe(id = "4", title = "Air fryer salmon", servings = 1, rating = 4.9, isVegetarian = false)
)

private fun previewRecipe(id: String, title: String, servings: Int, rating: Double, isVegetarian: Boolean) = Recipe(
    id = id,
    title = title,
    description = "",
    imageUrl = "",
    servings = servings,
    dietaryAttributes = if (isVegetarian) listOf(DietaryAttribute.Vegetarian) else emptyList(),
    ingredients = emptyList(),
    instructions = emptyList(),
    author = "ReciMe",
    rating = rating,
    saves = 0
)
