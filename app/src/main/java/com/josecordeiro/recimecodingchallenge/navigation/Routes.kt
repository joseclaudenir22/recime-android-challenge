package com.josecordeiro.recimecodingchallenge.navigation

import androidx.lifecycle.SavedStateHandle
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data class DetailRoute(val recipeId: String)

fun SavedStateHandle.detailRoute() = DetailRoute(recipeId = checkNotNull(get<String>(DetailRoute::recipeId.name)))
