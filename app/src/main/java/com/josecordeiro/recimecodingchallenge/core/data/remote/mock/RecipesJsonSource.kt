package com.josecordeiro.recimecodingchallenge.core.data.remote.mock

import android.content.res.AssetManager

fun interface RecipesJsonSource {
    fun read(): String
}

class AssetRecipesJsonSource(private val assets: AssetManager, private val fileName: String = DEFAULT_FILE_NAME) :
    RecipesJsonSource {
    override fun read(): String = assets.open(fileName).bufferedReader().use { it.readText() }

    private companion object {
        const val DEFAULT_FILE_NAME = "recipes.json"
    }
}
