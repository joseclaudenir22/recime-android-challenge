package com.josecordeiro.recimecodingchallenge.core.data.remote.mock

import com.josecordeiro.recimecodingchallenge.core.data.dto.RecipeDto
import com.josecordeiro.recimecodingchallenge.core.data.mapper.toDietaryAttribute
import com.josecordeiro.recimecodingchallenge.core.domain.model.DietaryAttribute
import java.text.Normalizer
import java.util.Locale

object RecipeFilter {

    private val combiningMarks = Regex("\\p{Mn}+")
    private val wordSeparators = Regex("[^\\p{L}\\p{N}]+")
    private val pluralSuffixes = listOf("s", "es")

    fun filter(recipes: List<RecipeDto>, query: SearchQuery): List<RecipeDto> {
        val textTerms = query.text.toWords()
        val included = query.includedIngredients.toPhrases()
        val excluded = query.excludedIngredients.toPhrases()
        return recipes.filter { recipe ->
            recipe.matchesVegetarian(query.onlyVegetarian) &&
                recipe.servings >= (query.minServings ?: 0) &&
                recipe.matchesText(textTerms) &&
                included.all { recipe.hasIngredient(it) } &&
                excluded.none { recipe.hasIngredient(it) }
        }
    }

    private fun RecipeDto.matchesVegetarian(onlyVegetarian: Boolean): Boolean = !onlyVegetarian || isVegetarian()

    private fun RecipeDto.isVegetarian(): Boolean =
        dietaryAttributes.any { it.toDietaryAttribute() == DietaryAttribute.Vegetarian }

    private fun RecipeDto.matchesText(terms: List<String>): Boolean {
        if (terms.isEmpty()) return true
        val searchable = listOf(title, description) + instructions
        val words = searchable.flatMap { it.toWords() }
        return terms.all { term -> words.any { it.startsWith(term) } }
    }

    private fun RecipeDto.hasIngredient(phrase: List<String>): Boolean =
        ingredients.any { it.name.toWords().containsPhrase(phrase) }

    private fun List<String>.containsPhrase(phrase: List<String>): Boolean =
        windowed(phrase.size).any { window -> window.zip(phrase).all { (word, term) -> isSameWord(word, term) } }

    private fun isSameWord(first: String, second: String): Boolean {
        val (shorter, longer) = if (first.length <= second.length) first to second else second to first
        return longer == shorter || pluralSuffixes.any { longer == shorter + it }
    }

    private fun Set<String>.toPhrases(): List<List<String>> = map { it.toWords() }.filter { it.isNotEmpty() }

    private fun String.toWords(): List<String> = Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(combiningMarks, "")
        .lowercase(Locale.ROOT)
        .split(wordSeparators)
        .filter { it.isNotEmpty() }
}
