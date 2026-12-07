package com.josecordeiro.recimecodingchallenge.core.data.repository

import com.josecordeiro.recimecodingchallenge.core.data.mapper.toDomain
import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import com.josecordeiro.recimecodingchallenge.core.domain.model.PopularIngredient
import com.josecordeiro.recimecodingchallenge.core.domain.model.RecipeSearchQuery
import com.josecordeiro.recimecodingchallenge.core.domain.model.ServingsFilter
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteRecipeRepositoryTest {

    private val api = FakeRecipeApi()
    private val repository = RemoteRecipeRepository(api)

    @Test
    fun `search returns mapped recipes on success`() = runTest {
        val dtos = listOf(recipeDto(id = "r-001"), recipeDto(id = "r-002", title = "Pad Thai"))
        api.recipes = dtos

        val result = repository.search(RecipeSearchQuery())

        assertEquals(DomainResult.Success(dtos.map { it.toDomain() }), result)
    }

    @Test
    fun `search sends query params following the api contract`() = runTest {
        repository.search(
            RecipeSearchQuery(
                text = "  egg  ",
                onlyVegetarian = true,
                minServings = ServingsFilter.TWO_PLUS,
                includedIngredients = setOf("tomato"),
                excludedIngredients = setOf("pork")
            )
        )

        val expected = FakeRecipeApi.SearchCall(
            query = "egg",
            vegetarian = true,
            minServings = 2,
            includedIngredients = listOf("tomato"),
            excludedIngredients = listOf("pork")
        )
        assertEquals(expected, api.lastSearch)
    }

    @Test
    fun `popular ingredients are mapped to the domain`() = runTest {
        val result = repository.getPopularIngredients()

        assertEquals(DomainResult.Success(listOf(PopularIngredient(name = "egg", emoji = "🥚"))), result)
    }

    @Test
    fun `default query sends neither vegetarian nor min servings`() = runTest {
        repository.search(RecipeSearchQuery())

        assertEquals(null, api.lastSearch?.vegetarian)
        assertEquals(null, api.lastSearch?.minServings)
    }

    @Test
    fun `io failure maps to no internet`() = runTest {
        api.failure = IOException("offline")

        assertEquals(DomainResult.Failure(NetworkError.NO_INTERNET), repository.search(RecipeSearchQuery()))
    }

    @Test
    fun `parsing failure maps to serialization`() = runTest {
        api.failure = SerializationException("bad json")

        assertEquals(DomainResult.Failure(NetworkError.SERIALIZATION), repository.search(RecipeSearchQuery()))
    }

    @Test
    fun `server error maps to server error`() = runTest {
        api.failure = httpException(code = 500)

        assertEquals(DomainResult.Failure(NetworkError.SERVER_ERROR), repository.search(RecipeSearchQuery()))
    }

    @Test
    fun `unexpected failure maps to unknown`() = runTest {
        api.failure = IllegalStateException("boom")

        assertEquals(DomainResult.Failure(NetworkError.UNKNOWN), repository.search(RecipeSearchQuery()))
    }

    @Test
    fun `getRecipe returns mapped recipe on success`() = runTest {
        val dto = recipeDto(id = "r-042")
        api.recipes = listOf(dto)

        assertEquals(DomainResult.Success(dto.toDomain()), repository.getRecipe("r-042"))
    }

    @Test
    fun `getRecipe maps 404 to not found`() = runTest {
        assertEquals(DomainResult.Failure(NetworkError.NOT_FOUND), repository.getRecipe("missing"))
    }

    @Test(expected = CancellationException::class)
    fun `cancellation is rethrown instead of mapped`() = runTest {
        api.failure = CancellationException("cancelled")

        repository.search(RecipeSearchQuery())
    }
}
