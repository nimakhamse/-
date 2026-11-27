package com.example.domain

import com.example.core.model.Difficulty
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.core.util.PersianTextNormalizer
import com.example.domain.model.PantryItem
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeFilter
import com.example.domain.model.RecipeIngredient
import com.example.domain.service.RecommendationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationEngineTest {
  private val engine = RecommendationEngine()
  private val today = 20_000L

  @Test
  fun `normalizer handles arabic characters, zwnj, and culinary synonyms`() {
    assertEquals("ماهی", PersianTextNormalizer.normalize("ماهي\u200C"))
    assertEquals("گوشت قرمز", PersianTextNormalizer.canonicalKey("گوشت گوسفندی"))
    assertEquals("رب گوجه", PersianTextNormalizer.canonicalKey("رب گوجه فرنگی"))
    assertTrue(PersianTextNormalizer.matchesIngredient("سینه مرغ", "مرغ"))
    assertTrue(PersianTextNormalizer.matchesIngredient("رب گوجه فرنگی", "رب"))
    assertEquals("۱۲", PersianTextNormalizer.formatInt(12, isPersian = true))
    assertEquals("۱ ساعت و ۳۰ دقیقه", PersianTextNormalizer.formatDurationMinutes(90, isPersian = true))
  }

  @Test
  fun `cookable recipe with all essential ingredients scores higher than missing essential`() {
    val cookableRecipe = sampleRecipe(
      id = 1L,
      title = "املت گوجه",
      ingredients = listOf(
        RecipeIngredient(1, 1, "گوجه فرنگی", 3.0, MeasurementUnit.PIECE, isEssential = true, isOptional = false),
        RecipeIngredient(2, 1, "تخم‌مرغ", 2.0, MeasurementUnit.PIECE, isEssential = true, isOptional = false),
      ),
    )
    val incompleteRecipe = sampleRecipe(
      id = 2L,
      title = "قورمه سبزی",
      ingredients = listOf(
        RecipeIngredient(3, 2, "گوشت قرمز", 400.0, MeasurementUnit.GRAM, isEssential = true, isOptional = false),
        RecipeIngredient(4, 2, "سبزی خورشتی", 500.0, MeasurementUnit.GRAM, isEssential = true, isOptional = false),
        RecipeIngredient(5, 2, "پیاز", 2.0, MeasurementUnit.PIECE, isEssential = true, isOptional = false),
      ),
    )

    val pantry = listOf(
      PantryItem(1, "گوجه", IngredientCategory.VEGETABLES, 4.0, MeasurementUnit.PIECE),
      PantryItem(2, "تخم‌مرغ", IngredientCategory.DAIRY, 4.0, MeasurementUnit.PIECE),
      PantryItem(3, "پیاز", IngredientCategory.VEGETABLES, 2.0, MeasurementUnit.PIECE),
    )

    val results = engine.recommend(listOf(incompleteRecipe, cookableRecipe), pantry, todayEpochDay = today)
    assertEquals(2, results.size)
    assertEquals(1L, results.first().recipe.id)
    assertTrue(results.first().isCookable)
    assertEquals(100, results.first().matchPercentage)
    assertFalse(results[1].isCookable)
    assertEquals(2, results[1].missingIngredients.size)
  }

  @Test
  fun `expiring soon ingredients boost recipe priority`() {
    val expiringRecipe = sampleRecipe(
      id = 10L,
      title = "نرگسی اسفناج",
      ingredients = listOf(
        RecipeIngredient(1, 10, "اسفناج", 300.0, MeasurementUnit.GRAM, isEssential = true),
        RecipeIngredient(2, 10, "تخم‌مرغ", 2.0, MeasurementUnit.PIECE, isEssential = true),
      ),
    )
    val nonExpiringRecipe = sampleRecipe(
      id = 11L,
      title = "املت گوجه",
      ingredients = listOf(
        RecipeIngredient(3, 11, "گوجه فرنگی", 3.0, MeasurementUnit.PIECE, isEssential = true),
        RecipeIngredient(4, 11, "تخم‌مرغ", 2.0, MeasurementUnit.PIECE, isEssential = true),
      ),
    )

    val pantry = listOf(
      PantryItem(1, "اسفناج", IngredientCategory.VEGETABLES, 400.0, MeasurementUnit.GRAM, expiryEpochDay = today + 1),
      PantryItem(2, "گوجه فرنگی", IngredientCategory.VEGETABLES, 4.0, MeasurementUnit.PIECE, expiryEpochDay = today + 15),
      PantryItem(3, "تخم‌مرغ", IngredientCategory.DAIRY, 6.0, MeasurementUnit.PIECE, expiryEpochDay = today + 10),
    )

    val results = engine.recommend(listOf(nonExpiringRecipe, expiringRecipe), pantry, todayEpochDay = today)
    assertEquals(10L, results.first().recipe.id)
    assertEquals(1, results.first().expiringMatchedCount)
    assertTrue(results.first().matchScore > results[1].matchScore)
  }

  @Test
  fun `optional ingredients add bonus and filters narrow results`() {
    val vegQuick = sampleRecipe(
      id = 20L,
      title = "کوکو سبزی",
      prep = 10,
      cook = 15,
      difficulty = Difficulty.EASY,
      isVeg = true,
      ingredients = listOf(
        RecipeIngredient(1, 20, "سبزی کوکو", 300.0, MeasurementUnit.GRAM, isEssential = true, isOptional = false),
        RecipeIngredient(2, 20, "تخم‌مرغ", 4.0, MeasurementUnit.PIECE, isEssential = true, isOptional = false),
        RecipeIngredient(3, 20, "گردو", 40.0, MeasurementUnit.GRAM, isEssential = false, isOptional = true),
      ),
    )
    val meatSlow = sampleRecipe(
      id = 21L,
      title = "فسنجان",
      prep = 30,
      cook = 120,
      difficulty = Difficulty.HARD,
      isVeg = false,
      ingredients = listOf(
        RecipeIngredient(4, 21, "گردو", 300.0, MeasurementUnit.GRAM, isEssential = true, isOptional = false),
        RecipeIngredient(5, 21, "مرغ", 500.0, MeasurementUnit.GRAM, isEssential = true, isOptional = false),
      ),
    )

    val pantry = listOf(
      PantryItem(1, "سبزی کوکو", IngredientCategory.VEGETABLES, 400.0, MeasurementUnit.GRAM),
      PantryItem(2, "تخم‌مرغ", IngredientCategory.DAIRY, 6.0, MeasurementUnit.PIECE),
      PantryItem(3, "گردو", IngredientCategory.FRUITS, 100.0, MeasurementUnit.GRAM),
    )

    val vegOnly = engine.recommend(
      listOf(vegQuick, meatSlow),
      pantry,
      filter = RecipeFilter(vegetarianOnly = true, maxTotalTimeMinutes = 30, onlyCookable = true),
      todayEpochDay = today,
    )
    assertEquals(1, vegOnly.size)
    assertEquals(20L, vegOnly.first().recipe.id)
    assertTrue(vegOnly.first().matchScore >= 80.0)
  }

  @Test
  fun `zero quantity pantry items are not matched`() {
    val recipe = sampleRecipe(
      id = 30L,
      title = "عدسی",
      ingredients = listOf(
        RecipeIngredient(1, 30, "عدس", 200.0, MeasurementUnit.GRAM, isEssential = true),
      ),
    )
    val pantry = listOf(
      PantryItem(1, "عدس", IngredientCategory.GRAINS, 0.0, MeasurementUnit.GRAM),
    )
    val res = engine.recommend(listOf(recipe), pantry, todayEpochDay = today)
    assertFalse(res.first().isCookable)
    assertEquals(0, res.first().matchPercentage)
  }

  private fun sampleRecipe(
    id: Long,
    title: String,
    prep: Int = 10,
    cook: Int = 20,
    difficulty: Difficulty = Difficulty.EASY,
    isVeg: Boolean = true,
    ingredients: List<RecipeIngredient>,
  ): Recipe = Recipe(
    id = id,
    title = title,
    description = title,
    prepTimeMinutes = prep,
    cookTimeMinutes = cook,
    difficulty = difficulty,
    servings = 4,
    isVegetarian = isVeg,
    ingredients = ingredients,
  )
}
