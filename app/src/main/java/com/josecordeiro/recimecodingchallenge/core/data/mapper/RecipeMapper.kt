package com.josecordeiro.recimecodingchallenge.core.data.mapper

import com.josecordeiro.recimecodingchallenge.core.data.dto.IngredientDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.PopularIngredientDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipeDto
import com.josecordeiro.recimecodingchallenge.core.domain.model.DietaryAttribute
import com.josecordeiro.recimecodingchallenge.core.domain.model.Ingredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe

fun RecipeDto.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    servings = servings,
    dietaryAttributes = dietaryAttributes.map { it.toDietaryAttribute() }.distinct(),
    ingredients = ingredients.map { it.toDomain() },
    instructions = instructions,
    author = author,
    rating = rating,
    saves = saves
)

fun IngredientDto.toDomain(): Ingredient = Ingredient(
    name = name,
    quantity = quantity,
    unit = unit
)

private const val DIET_VEGETARIAN = "vegetarian"
private const val DIET_VEGAN = "vegan"
private const val DIET_GLUTEN_FREE = "gluten-free"
private const val DIET_DAIRY_FREE = "dairy-free"

fun String.toDietaryAttribute(): DietaryAttribute = when (trim().lowercase()) {
    DIET_VEGETARIAN -> DietaryAttribute.Vegetarian
    DIET_VEGAN -> DietaryAttribute.Vegan
    DIET_GLUTEN_FREE -> DietaryAttribute.GlutenFree
    DIET_DAIRY_FREE -> DietaryAttribute.DairyFree
    else -> DietaryAttribute.Unknown(raw = this)
}

fun PopularIngredientDto.toDomain(): PopularIngredient = PopularIngredient(name = name, emoji = emoji)
