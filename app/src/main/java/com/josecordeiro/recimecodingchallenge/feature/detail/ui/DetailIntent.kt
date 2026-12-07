package com.josecordeiro.recimecodingchallenge.feature.detail.ui

sealed interface DetailIntent {
    data object Retry : DetailIntent
}
