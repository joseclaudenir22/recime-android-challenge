package com.josecordeiro.recimecodingchallenge.core.data.di

import com.josecordeiro.recimecodingchallenge.core.data.repository.RemoteRecipeRepository
import com.josecordeiro.recimecodingchallenge.core.domain.repository.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    fun bindRecipeRepository(impl: RemoteRecipeRepository): RecipeRepository
}
