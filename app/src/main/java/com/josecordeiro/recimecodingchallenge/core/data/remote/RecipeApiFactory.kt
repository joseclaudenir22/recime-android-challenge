package com.josecordeiro.recimecodingchallenge.core.data.remote

import com.josecordeiro.recimecodingchallenge.core.data.dto.recipeApiJson
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

const val RECIPE_API_BASE_URL = "https://api.recime.test/"

fun createRecipeApi(
    okHttpClient: OkHttpClient,
    baseUrl: String = RECIPE_API_BASE_URL,
    json: Json = recipeApiJson
): RecipeApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(okHttpClient)
    .addConverterFactory(json.asConverterFactory(RecipeApi.JSON_CONTENT_TYPE.toMediaType()))
    .build()
    .create()
