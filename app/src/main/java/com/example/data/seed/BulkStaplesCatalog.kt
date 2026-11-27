package com.example.data.seed

import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.domain.model.BulkStapleTemplate

object BulkStaplesCatalog {
  val staples: List<BulkStapleTemplate> = listOf(
    BulkStapleTemplate("پیاز", IngredientCategory.VEGETABLES, 4.0, MeasurementUnit.PIECE, "🧅", 14),
    BulkStapleTemplate("سیب‌زمینی", IngredientCategory.VEGETABLES, 5.0, MeasurementUnit.PIECE, "🥔", 21),
    BulkStapleTemplate("گوجه فرنگی", IngredientCategory.VEGETABLES, 4.0, MeasurementUnit.PIECE, "🍅", 5),
    BulkStapleTemplate("سیر", IngredientCategory.VEGETABLES, 1.0, MeasurementUnit.PIECE, "🧄", 30),
    BulkStapleTemplate("سبزی خورشتی", IngredientCategory.VEGETABLES, 400.0, MeasurementUnit.GRAM, "🥬", 3),
    BulkStapleTemplate("برنج", IngredientCategory.GRAINS, 2.0, MeasurementUnit.KILOGRAM, "🍚", 180),
    BulkStapleTemplate("عدس", IngredientCategory.GRAINS, 500.0, MeasurementUnit.GRAM, "🫘", 180),
    BulkStapleTemplate("لپه", IngredientCategory.GRAINS, 400.0, MeasurementUnit.GRAM, "🟡", 180),
    BulkStapleTemplate("لوبیا قرمز", IngredientCategory.GRAINS, 400.0, MeasurementUnit.GRAM, "🫘", 180),
    BulkStapleTemplate("ماکارونی", IngredientCategory.GRAINS, 1.0, MeasurementUnit.PACK, "🍝", 180),
    BulkStapleTemplate("تخم‌مرغ", IngredientCategory.DAIRY, 6.0, MeasurementUnit.PIECE, "🥚", 10),
    BulkStapleTemplate("ماست", IngredientCategory.DAIRY, 500.0, MeasurementUnit.GRAM, "🥣", 4),
    BulkStapleTemplate("پنیر", IngredientCategory.DAIRY, 250.0, MeasurementUnit.GRAM, "🧀", 7),
    BulkStapleTemplate("شیر", IngredientCategory.DAIRY, 1.0, MeasurementUnit.LITER, "🥛", 3),
    BulkStapleTemplate("کره", IngredientCategory.DAIRY, 100.0, MeasurementUnit.GRAM, "🧈", 20),
    BulkStapleTemplate("مرغ", IngredientCategory.MEAT, 800.0, MeasurementUnit.GRAM, "🍗", 3),
    BulkStapleTemplate("گوشت قرمز", IngredientCategory.MEAT, 500.0, MeasurementUnit.GRAM, "🥩", 3),
    BulkStapleTemplate("گوشت چرخ کرده", IngredientCategory.MEAT, 400.0, MeasurementUnit.GRAM, "🍖", 2),
    BulkStapleTemplate("رب گوجه", IngredientCategory.OILS, 250.0, MeasurementUnit.GRAM, "🥫", 30),
    BulkStapleTemplate("روغن", IngredientCategory.OILS, 1.0, MeasurementUnit.LITER, "🫒", 120),
    BulkStapleTemplate("زعفران", IngredientCategory.SPICES, 2.0, MeasurementUnit.GRAM, "🌺", 365),
    BulkStapleTemplate("زردچوبه", IngredientCategory.SPICES, 50.0, MeasurementUnit.GRAM, "✨", 365),
    BulkStapleTemplate("لیمو عمانی", IngredientCategory.SPICES, 6.0, MeasurementUnit.PIECE, "🍋", 180),
    BulkStapleTemplate("زرشک", IngredientCategory.FRUITS, 150.0, MeasurementUnit.GRAM, "🍒", 90),
  )
}
