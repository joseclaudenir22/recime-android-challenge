package com.josecordeiro.recimecodingchallenge.feature.home.ui

sealed interface HomeIntent {
    data object Retry : HomeIntent
}
