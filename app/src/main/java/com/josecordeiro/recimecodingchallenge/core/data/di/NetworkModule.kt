package com.josecordeiro.recimecodingchallenge.core.data.di

import com.josecordeiro.recimecodingchallenge.core.data.dto.recipeApiJson
import com.josecordeiro.recimecodingchallenge.core.data.remote.RecipeApi
import com.josecordeiro.recimecodingchallenge.core.data.remote.createRecipeApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = recipeApiJson

    @Provides
    @Singleton
    fun provideRecipeApi(okHttpClient: OkHttpClient, json: Json): RecipeApi =
        createRecipeApi(okHttpClient = okHttpClient, json = json)
}
