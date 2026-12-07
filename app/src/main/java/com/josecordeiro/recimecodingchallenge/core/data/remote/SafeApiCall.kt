package com.josecordeiro.recimecodingchallenge.core.data.remote

import com.josecordeiro.recimecodingchallenge.core.domain.DomainResult
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError
import java.io.IOException
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

@Suppress("TooGenericExceptionCaught", "SwallowedException")
internal suspend fun <T> safeApiCall(block: suspend () -> T): DomainResult<T, NetworkError> = try {
    DomainResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    DomainResult.Failure(NetworkError.NO_INTERNET)
} catch (e: HttpException) {
    DomainResult.Failure(e.toNetworkError())
} catch (e: SerializationException) {
    DomainResult.Failure(NetworkError.SERIALIZATION)
} catch (e: Exception) {
    DomainResult.Failure(NetworkError.UNKNOWN)
}

private fun HttpException.toNetworkError(): NetworkError = when (code()) {
    HTTP_NOT_FOUND -> NetworkError.NOT_FOUND
    else -> NetworkError.SERVER_ERROR
}
