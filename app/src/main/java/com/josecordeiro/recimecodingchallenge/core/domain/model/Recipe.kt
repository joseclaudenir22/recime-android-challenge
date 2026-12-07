package com.josecordeiro.recimecodingchallenge.core.domain.model

data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val servings: Int,
    val dietaryAttributes: List<DietaryAttribute>,
    val ingredients: List<Ingredient>,
    val instructions: List<String>,
    val author: String,
    val rating: Double,
    val saves: Int
) {
    val isVegetarian: Boolean
        get() = DietaryAttribute.Vegetarian in dietaryAttributes
}
