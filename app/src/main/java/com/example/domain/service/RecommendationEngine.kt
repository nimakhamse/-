package com.example.domain.service

import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.MatchedIngredientInfo
import com.example.domain.model.PantryItem
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeFilter
import com.example.domain.model.RecipeIngredient
import com.example.domain.model.RecipeRecommendation
import kotlin.math.roundToInt

/**
 * Pure local scoring engine that ranks recipes against available pantry items,
 * prioritizing essential ingredient matches, optional garnishes, and soon-to-expire ingredients.
 */
class RecommendationEngine {

  fun recommend(
    recipes: List<Recipe>,
    pantryItems: List<PantryItem>,
    filter: RecipeFilter = RecipeFilter(),
    todayEpochDay: Long = currentEpochDay(),
  ): List<RecipeRecommendation> {
    val activePantry = pantryItems.filter { it.quantity > 0.0 }
    val normalizedQuery = PersianTextNormalizer.normalize(filter.query)

    return recipes.asSequence()
      .filter { recipe ->
        if (filter.vegetarianOnly && !recipe.isVegetarian) return@filter false
        if (filter.maxTotalTimeMinutes != null && recipe.totalTimeMinutes > filter.maxTotalTimeMinutes) {
          return@filter false
        }
        if (filter.difficulty != null && recipe.difficulty != filter.difficulty) return@filter false
        if (normalizedQuery.isNotEmpty()) {
          val haystack = buildString {
            append(PersianTextNormalizer.normalize(recipe.title))
            append(' ')
            append(PersianTextNormalizer.normalize(recipe.titleEn))
            append(' ')
            append(PersianTextNormalizer.normalize(recipe.description))
            append(' ')
            recipe.tags.forEach { append(PersianTextNormalizer.normalize(it)).append(' ') }
            recipe.ingredients.forEach { append(PersianTextNormalizer.normalize(it.name)).append(' ') }
          }
          if (!haystack.contains(normalizedQuery)) return@filter false
        }
        true
      }
      .map { recipe -> scoreRecipe(recipe, activePantry, todayEpochDay) }
      .filter { recommendation ->
        !filter.onlyCookable || recommendation.isCookable
      }
      .sortedWith(
        compareByDescending<RecipeRecommendation> { it.matchScore }
          .thenByDescending { it.isCookable }
          .thenByDescending { it.expiringMatchedCount }
          .thenByDescending { it.matchPercentage }
          .thenBy { it.recipe.totalTimeMinutes }
      )
      .toList()
  }

  fun scoreRecipe(
    recipe: Recipe,
    pantryItems: List<PantryItem>,
    todayEpochDay: Long = currentEpochDay(),
  ): RecipeRecommendation {
    if (recipe.ingredients.isEmpty()) {
      return RecipeRecommendation(
        recipe = recipe,
        matchScore = 0.0,
        matchPercentage = 0,
        matchedIngredients = emptyList(),
        missingIngredients = emptyList(),
        expiringMatchedCount = 0,
        isCookable = false,
      )
    }

    val matched = mutableListOf<MatchedIngredientInfo>()
    val missing = mutableListOf<RecipeIngredient>()
    val usedExpiringPantryIds = mutableSetOf<Long>()
    var expiryBonus = 0.0
    var expiringMatchedCount = 0

    var essentialCount = 0
    var missingEssentialCount = 0
    var matchedOptionalCount = 0

    for (ingredient in recipe.ingredients) {
      if (ingredient.isEssential) essentialCount++

      val matchingPantry = pantryItems
        .filter { PersianTextNormalizer.matchesIngredient(it.name, ingredient.name) }
        .minByOrNull { it.expiryEpochDay ?: Long.MAX_VALUE }

      if (matchingPantry != null) {
        val daysLeft = matchingPantry.expiryEpochDay?.let { it - todayEpochDay }
        matched.add(MatchedIngredientInfo(ingredient, matchingPantry, daysLeft))

        if (ingredient.isOptional) {
          matchedOptionalCount++
        }

        if (daysLeft != null && daysLeft in 0..5 && usedExpiringPantryIds.add(matchingPantry.id)) {
          val itemBoost = when {
            daysLeft <= 1 -> 10.0
            daysLeft <= 3 -> 6.0
            else -> 3.0
          }
          expiryBonus = (expiryBonus + itemBoost).coerceAtMost(20.0)
          if (daysLeft <= 3) {
            expiringMatchedCount++
          }
        }
      } else {
        missing.add(ingredient)
        if (ingredient.isEssential) {
          missingEssentialCount++
        }
      }
    }

    val totalCount = recipe.ingredients.size.toDouble()
    val baseRatio = matched.size.toDouble() / totalCount
    val baseScore = baseRatio * 50.0
    val allEssentialBonus = if (essentialCount > 0 && missingEssentialCount == 0) 25.0 else 0.0
    val missingEssentialPenalty = (missingEssentialCount * 15.0).coerceAtMost(45.0)
    val optionalBonus = (matchedOptionalCount * 5.0).coerceAtMost(10.0)

    val finalScore = (baseScore + allEssentialBonus - missingEssentialPenalty + optionalBonus + expiryBonus)
      .coerceAtLeast(0.0)

    val matchPercentage = (baseRatio * 100.0).roundToInt().coerceIn(0, 100)
    val isCookable = missingEssentialCount == 0

    return RecipeRecommendation(
      recipe = recipe,
      matchScore = finalScore,
      matchPercentage = matchPercentage,
      matchedIngredients = matched,
      missingIngredients = missing,
      expiringMatchedCount = expiringMatchedCount,
      isCookable = isCookable,
    )
  }

  companion object {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long =
      nowMillis / MILLIS_PER_DAY
  }
}
