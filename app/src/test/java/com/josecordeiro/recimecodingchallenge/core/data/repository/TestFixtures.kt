package com.josecordeiro.recimecodingchallenge.core.data.repository

import com.josecordeiro.recimecodingchallenge.core.data.dto.IngredientDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipeDto
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

fun recipeDto(id: String = "r-001", title: String = "Shakshuka") = RecipeDto(
    id = id,
    title = title,
    description = "Eggs poached in tomato sauce.",
    imageUrl = "https://example.com/$id.jpg",
    servings = 4,
    dietaryAttributes = listOf("vegetarian"),
    ingredients = listOf(IngredientDto(name = "egg", quantity = 4.0)),
    instructions = listOf("Crack the eggs."),
    author = "Leila Haddad",
    rating = 4.8,
    saves = 100
)

fun httpException(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))
