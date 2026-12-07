package com.josecordeiro.recimecodingchallenge.core.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(val recipes: List<RecipeDto>, val total: Int)

@Serializable
data class RecipeDto(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val servings: Int,
    val dietaryAttributes: List<String> = emptyList(),
    val ingredients: List<IngredientDto>,
    val instructions: List<String>,
    val author: String,
    val rating: Double,
    val saves: Int
)

@Serializable
data class IngredientDto(val name: String, val quantity: Double? = null, val unit: String? = null)

@Serializable
data class IngredientsResponseDto(val ingredients: List<PopularIngredientDto>)

@Serializable
data class PopularIngredientDto(val name: String, val emoji: String)
