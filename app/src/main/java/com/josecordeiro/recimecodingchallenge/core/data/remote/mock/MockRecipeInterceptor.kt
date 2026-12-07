package com.josecordeiro.recimecodingchallenge.core.data.remote.mock

import com.josecordeiro.recimecodingchallenge.core.data.dto.IngredientsResponseDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipeDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipesResponseDto
import com.josecordeiro.recimecodingchallenge.core.data.dto.recipeApiJson
import com.josecordeiro.recimecodingchallenge.core.data.remote.RecipeApi
import java.io.IOException
import java.net.HttpURLConnection.HTTP_INTERNAL_ERROR
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_OK
import kotlin.random.Random
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockRecipeInterceptor(
    private val source: RecipesJsonSource,
    private val config: MockApiConfig = MockApiConfig(),
    private val random: Random = Random.Default,
    private val json: Json = recipeApiJson
) : Interceptor {

    private val catalogBody: String by lazy { source.read() }

    private val recipes: List<RecipeDto>? by lazy { decodeCatalogOrNull() }

    override fun intercept(chain: Interceptor.Chain): Response {
        Thread.sleep(config.latency.inWholeMilliseconds)
        if (chain.call().isCanceled()) throw IOException(CANCELED_MESSAGE)

        val request = chain.request()
        if (random.nextFloat() < config.failureRate) return simulateFailure(request)

        val segments = request.url.pathSegments
        return when {
            segments == listOf(RecipeApi.RECIPES_PATH) -> request.withCatalog { search(request, it) }
            segments == listOf(RecipeApi.INGREDIENTS_PATH) -> popularIngredients(request)
            segments.size == 2 && segments.first() == RecipeApi.RECIPES_PATH ->
                request.withCatalog { recipeDetail(request, segments.last(), it) }
            else -> request.respond(HTTP_NOT_FOUND, errorBody(UNKNOWN_ROUTE_MESSAGE.format(request.url.encodedPath)))
        }
    }

    private fun search(request: Request, recipes: List<RecipeDto>): Response {
        val matches = RecipeFilter.filter(recipes, request.url.toSearchQuery())
        val response = RecipesResponseDto(recipes = matches, total = matches.size)
        return request.respond(HTTP_OK, json.encodeToString(response))
    }

    private fun popularIngredients(request: Request): Response =
        request.respond(HTTP_OK, json.encodeToString(IngredientsResponseDto(PopularIngredients.all)))

    private fun recipeDetail(request: Request, id: String, recipes: List<RecipeDto>): Response {
        val recipe = recipes.find { it.id == id }
            ?: return request.respond(HTTP_NOT_FOUND, errorBody(RECIPE_NOT_FOUND_MESSAGE.format(id)))
        return request.respond(HTTP_OK, json.encodeToString(recipe))
    }

    private fun decodeCatalogOrNull(): List<RecipeDto>? = try {
        json.decodeFromString<RecipesResponseDto>(catalogBody).recipes
    } catch (ignored: SerializationException) {
        null
    }

    private inline fun Request.withCatalog(handle: (List<RecipeDto>) -> Response): Response =
        recipes?.let(handle) ?: respond(HTTP_OK, catalogBody)

    private fun simulateFailure(request: Request): Response {
        if (random.nextBoolean()) throw IOException(SIMULATED_NETWORK_FAILURE_MESSAGE)
        return request.respond(HTTP_INTERNAL_ERROR, errorBody(SIMULATED_SERVER_ERROR_MESSAGE))
    }

    private fun HttpUrl.toSearchQuery() = SearchQuery(
        text = queryParameter(RecipeApi.PARAM_QUERY).orEmpty(),
        onlyVegetarian = queryParameter(RecipeApi.PARAM_VEGETARIAN)?.toBooleanStrictOrNull() == true,
        minServings = queryParameter(RecipeApi.PARAM_MIN_SERVINGS)?.toIntOrNull(),
        includedIngredients = queryParameterValues(RecipeApi.PARAM_INCLUDE).filterNotNull().toSet(),
        excludedIngredients = queryParameterValues(RecipeApi.PARAM_EXCLUDE).filterNotNull().toSet()
    )

    private fun errorBody(message: String) = """{"error":${json.encodeToString(message)}}"""

    private fun Request.respond(code: Int, body: String): Response = Response.Builder()
        .request(this)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message(if (code == HTTP_OK) STATUS_OK else STATUS_ERROR)
        .body(body.toResponseBody(JSON_MEDIA_TYPE))
        .build()

    private companion object {
        const val CANCELED_MESSAGE = "Canceled"
        const val UNKNOWN_ROUTE_MESSAGE = "Unknown route %s"
        const val RECIPE_NOT_FOUND_MESSAGE = "Recipe %s not found"
        const val SIMULATED_NETWORK_FAILURE_MESSAGE = "Simulated network failure"
        const val SIMULATED_SERVER_ERROR_MESSAGE = "Simulated server error"
        const val STATUS_OK = "OK"
        const val STATUS_ERROR = "Error"
        val JSON_MEDIA_TYPE = RecipeApi.JSON_CONTENT_TYPE.toMediaType()
    }
}

fun mockRecipeOkHttpClient(interceptor: MockRecipeInterceptor): OkHttpClient =
    OkHttpClient.Builder().addInterceptor(interceptor).build()
