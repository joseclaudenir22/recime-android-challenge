package com.josecordeiro.recimecodingchallenge.core.domain.model

sealed interface DietaryAttribute {
    data object Vegetarian : DietaryAttribute

    data object Vegan : DietaryAttribute

    data object GlutenFree : DietaryAttribute

    data object DairyFree : DietaryAttribute

    data class Unknown(val raw: String) : DietaryAttribute
}
