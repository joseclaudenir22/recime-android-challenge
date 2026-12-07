package com.josecordeiro.recimecodingchallenge.testing

import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.Recipe
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.repository.RecipeRepository
import kotlin.time.Duration
import kotlinx.coroutines.delay

class FakeRecipeRepository : RecipeRepository {
    val searchedQueries = mutableListOf<RecipeSearchQuery>()
    val completedQueries = mutableListOf<RecipeSearchQuery>()
    var searchDelay: Duration = Duration.ZERO
    var searchResult: DomainResult<List<Recipe>, NetworkError> = DomainResult.Success(emptyList())
    val requestedRecipeIds = mutableListOf<String>()
    var recipeResult: DomainResult<Recipe, NetworkError> = DomainResult.Success(recipe())

    override suspend fun search(query: RecipeSearchQuery): DomainResult<List<Recipe>, NetworkError> {
        searchedQueries += query
        delay(searchDelay)
        completedQueries += query
        return searchResult
    }

    var popularIngredientsResult: DomainResult<List<PopularIngredient>, NetworkError> =
        DomainResult.Success(listOf(PopularIngredient(name = "egg", emoji = "🥚")))

    override suspend fun getPopularIngredients(): DomainResult<List<PopularIngredient>, NetworkError> =
        popularIngredientsResult

    override suspend fun getRecipe(id: String): DomainResult<Recipe, NetworkError> {
        requestedRecipeIds += id
        return recipeResult
    }
}

fun recipe(id: String = "r-001", title: String = "Tomato soup") = Recipe(
    id = id,
    title = title,
    description = "",
    imageUrl = "",
    servings = 2,
    dietaryAttributes = emptyList(),
    ingredients = emptyList(),
    instructions = emptyList(),
    author = "ReciMe",
    rating = 4.5,
    saves = 0
)
