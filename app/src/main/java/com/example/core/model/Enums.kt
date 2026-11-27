package com.example.core.model

enum class IngredientCategory(
  val key: String,
  val labelFa: String,
  val labelEn: String,
  val defaultEmoji: String,
) {
  VEGETABLES("VEGETABLES", "سبزیجات", "Vegetables", "🥬"),
  MEAT("MEAT", "گوشت و مرغ", "Meat & Poultry", "🍖"),
  DAIRY("DAIRY", "لبنیات و تخم‌مرغ", "Dairy & Eggs", "🧀"),
  GRAINS("GRAINS", "غلات و حبوبات", "Grains & Legumes", "🌾"),
  SPICES("SPICES", "ادویه و چاشنی", "Spices & Herbs", "🧂"),
  OILS("OILS", "روغن و سس", "Oils & Sauces", "🫒"),
  FRUITS("FRUITS", "میوه و خشکبار", "Fruits & Nuts", "🍋"),
  OTHER("OTHER", "سایر", "Other", "🧺");

  companion object {
    fun fromKey(key: String): IngredientCategory =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OTHER
  }
}

enum class MeasurementUnit(
  val key: String,
  val labelFa: String,
  val labelEn: String,
) {
  GRAM("g", "گرم", "g"),
  KILOGRAM("kg", "کیلوگرم", "kg"),
  MILLILITER("ml", "میلی‌لیتر", "ml"),
  LITER("l", "لیتر", "L"),
  PIECE("piece", "عدد", "pcs"),
  SPOON("spoon", "قاشق", "tbsp"),
  CUP("cup", "پیمانه", "cup"),
  PACK("pack", "بسته", "pack");

  companion object {
    fun fromKey(key: String): MeasurementUnit =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PIECE
  }
}

enum class Difficulty(
  val key: String,
  val labelFa: String,
  val labelEn: String,
) {
  EASY("EASY", "آسان", "Easy"),
  MEDIUM("MEDIUM", "متوسط", "Medium"),
  HARD("HARD", "مجلسی / سخت", "Hard");

  companion object {
    fun fromKey(key: String): Difficulty =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MEDIUM
  }
}

enum class AppThemeMode(val key: String) {
  SYSTEM("SYSTEM"),
  LIGHT("LIGHT"),
  DARK("DARK");

  companion object {
    fun fromKey(key: String): AppThemeMode =
      entries.firstOrNull { it.key == key } ?: SYSTEM
  }
}

enum class AppLanguage(val key: String, val isRtl: Boolean) {
  PERSIAN("fa", true),
  ENGLISH("en", false);

  companion object {
    fun fromKey(key: String): AppLanguage =
      entries.firstOrNull { it.key == key } ?: PERSIAN
  }
}

enum class UnitSystem(val key: String) {
  METRIC("METRIC"),
  TRADITIONAL("TRADITIONAL");

  companion object {
    fun fromKey(key: String): UnitSystem =
      entries.firstOrNull { it.key == key } ?: METRIC
  }
}
