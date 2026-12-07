package com.josecordeiro.recimecodingchallenge.core.domain

sealed interface DomainResult<out D, out E : RootError> {
    data class Success<out D>(val data: D) : DomainResult<D, Nothing>

    data class Failure<out E : RootError>(val error: E) : DomainResult<Nothing, E>
}
