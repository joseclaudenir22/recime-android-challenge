package com.josecordeiro.recimecodingchallenge.core.data.remote.mock

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class MockApiConfig(val latency: Duration = DEFAULT_LATENCY, val failureRate: Float = 0f) {
    init {
        require(!latency.isNegative()) { "latency must not be negative, was $latency" }
        require(failureRate in 0f..1f) { "failureRate must be in 0..1, was $failureRate" }
    }

    private companion object {
        val DEFAULT_LATENCY = 800.milliseconds
    }
}
