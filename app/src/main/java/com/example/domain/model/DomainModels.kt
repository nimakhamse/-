package com.example.domain.model

import com.example.core.model.AppLanguage
import com.example.core.model.AppThemeMode
import com.example.core.model.Difficulty
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.core.model.UnitSystem

data class PantryItem(
  val id: Long = 0,
  val name: String,
  val category: IngredientCategory,
  val quantity: Double,
  val unit: MeasurementUnit,
  val expiryEpochDay: Long? = null,
  val emoji: String = category.defaultEmoji,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

data class RecipeIngredient(
  val id: Long = 0,
  val recipeId: Long = 0,
  val name: String,
  val quantity: Double,
  val unit: MeasurementUnit,
  val isEssential: Boolean = true,
  val isOptional: Boolean = false,
  val sortOrder: Int = 0,
)

data class RecipeStep(
  val id: Long = 0,
  val recipeId: Long = 0,
  val stepNumber: Int,
  val instruction: String,
  val durationSeconds: Int? = null,
)

data class Recipe(
  val id: Long = 0,
  val title: String,
  val titleEn: String = "",
  val description: String,
  val prepTimeMinutes: Int,
  val cookTimeMinutes: Int,
  val difficulty: Difficulty,
  val servings: Int,
  val tags: List<String> = emptyList(),
  val imageKey: String = "feast",
  val isVegetarian: Boolean = false,
  val isCustom: Boolean = false,
  val ingredients: List<RecipeIngredient> = emptyList(),
  val steps: List<RecipeStep> = emptyList(),
  val createdAt: Long = System.currentTimeMillis(),
) {
  val totalTimeMinutes: Int
    get() = prepTimeMinutes + cookTimeMinutes
}

data class ShoppingItem(
  val id: Long = 0,
  val name: String,
  val category: IngredientCategory = IngredientCategory.OTHER,
  val quantity: Double = 1.0,
  val unit: MeasurementUnit = MeasurementUnit.PIECE,
  val sourceRecipeId: Long? = null,
  val isChecked: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

data class RecipeFilter(
  val query: String = "",
  val maxTotalTimeMinutes: Int? = null,
  val vegetarianOnly: Boolean = false,
  val difficulty: Difficulty? = null,
  val onlyCookable: Boolean = false,
)

data class MatchedIngredientInfo(
  val ingredient: RecipeIngredient,
  val pantryItem: PantryItem,
  val daysUntilExpiry: Long?,
)

data class RecipeRecommendation(
  val recipe: Recipe,
  val matchScore: Double,
  val matchPercentage: Int,
  val matchedIngredients: List<MatchedIngredientInfo>,
  val missingIngredients: List<RecipeIngredient>,
  val expiringMatchedCount: Int,
  val isCookable: Boolean,
)

data class PantryStats(
  val totalPantryItems: Int = 0,
  val expiringSoonCount: Int = 0,
  val cookableRecipesCount: Int = 0,
  val totalRecipesCount: Int = 0,
)

data class AppSettings(
  val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  val language: AppLanguage = AppLanguage.PERSIAN,
  val unitSystem: UnitSystem = UnitSystem.METRIC,
)

data class BulkStapleTemplate(
  val name: String,
  val category: IngredientCategory,
  val defaultQuantity: Double,
  val defaultUnit: MeasurementUnit,
  val emoji: String,
  val defaultExpiryDays: Int? = null,
)
