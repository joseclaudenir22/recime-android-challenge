package com.josecordeiro.recimecodingchallenge.core.ui

import androidx.annotation.StringRes
import com.josecordeiro.recimecodingchallenge.R
import com.josecordeiro.recimecodingchallenge.core.domain.NetworkError

data class NetworkErrorMessage(
    @param:StringRes val title: Int,
    @param:StringRes val message: Int,
    val isRetryable: Boolean
)

fun NetworkError.toMessage(): NetworkErrorMessage = when (this) {
    NetworkError.NO_INTERNET -> NetworkErrorMessage(
        title = R.string.error_no_internet_title,
        message = R.string.error_no_internet_message,
        isRetryable = true
    )
    NetworkError.SERVER_ERROR -> NetworkErrorMessage(
        title = R.string.error_server_title,
        message = R.string.error_server_message,
        isRetryable = true
    )
    NetworkError.UNKNOWN -> NetworkErrorMessage(
        title = R.string.error_unknown_title,
        message = R.string.error_unknown_message,
        isRetryable = true
    )
    NetworkError.NOT_FOUND -> NetworkErrorMessage(
        title = R.string.error_not_found_title,
        message = R.string.error_not_found_message,
        isRetryable = false
    )
    NetworkError.SERIALIZATION -> NetworkErrorMessage(
        title = R.string.error_unreadable_title,
        message = R.string.error_unreadable_message,
        isRetryable = false
    )
}
