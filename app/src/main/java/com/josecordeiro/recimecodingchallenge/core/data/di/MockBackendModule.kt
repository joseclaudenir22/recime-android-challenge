package com.josecordeiro.recimecodingchallenge.core.data.di

import android.content.Context
import com.josecordeiro.recimecodingchallenge.BuildConfig
import com.josecordeiro.recimecodingchallenge.core.data.remote.mock.AssetRecipesJsonSource
import com.josecordeiro.recimecodingchallenge.core.data.remote.mock.MockApiConfig
import com.josecordeiro.recimecodingchallenge.core.data.remote.mock.MockRecipeInterceptor
import com.josecordeiro.recimecodingchallenge.core.data.remote.mock.RecipesJsonSource
import com.josecordeiro.recimecodingchallenge.core.data.remote.mock.mockRecipeOkHttpClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object MockBackendModule {

    @Provides
    fun provideRecipesJsonSource(@ApplicationContext context: Context): RecipesJsonSource =
        AssetRecipesJsonSource(context.assets)

    @Provides
    fun provideMockApiConfig(): MockApiConfig = MockApiConfig(failureRate = BuildConfig.MOCK_FAILURE_RATE)

    @Provides
    @Singleton
    fun provideOkHttpClient(source: RecipesJsonSource, config: MockApiConfig, json: Json): OkHttpClient =
        mockRecipeOkHttpClient(MockRecipeInterceptor(source = source, config = config, json = json))
}
