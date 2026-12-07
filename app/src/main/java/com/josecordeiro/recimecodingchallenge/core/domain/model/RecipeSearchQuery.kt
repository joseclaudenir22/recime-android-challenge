package com.josecordeiro.recimecodingchallenge.core.domain.model

data class RecipeSearchQuery(
    val text: String = "",
    val onlyVegetarian: Boolean = false,
    val minServings: ServingsFilter = ServingsFilter.ANY,
    val includedIngredients: Set<String> = emptySet(),
    val excludedIngredients: Set<String> = emptySet()
) {
    fun hasFilters(): Boolean = onlyVegetarian ||
        minServings != ServingsFilter.ANY ||
        includedIngredients.isNotEmpty() ||
        excludedIngredients.isNotEmpty()

    fun isEmpty(): Boolean = text.isBlank() && !hasFilters()

    fun activeFilterCount(): Int = listOf(
        onlyVegetarian,
        minServings != ServingsFilter.ANY,
        includedIngredients.isNotEmpty(),
        excludedIngredients.isNotEmpty()
    ).count { it }
}

fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item

enum class ServingsFilter(val min: Int?) {
    ANY(null),
    TWO_PLUS(2),
    FOUR_PLUS(4),
    SIX_PLUS(6)
}
