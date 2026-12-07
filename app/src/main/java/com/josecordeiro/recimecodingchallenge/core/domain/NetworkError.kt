package com.josecordeiro.recimecodingchallenge.core.domain

enum class NetworkError : RootError {
    NO_INTERNET,
    NOT_FOUND,
    SERVER_ERROR,
    SERIALIZATION,
    UNKNOWN
}
