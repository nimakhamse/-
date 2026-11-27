package com.example.core.util

import java.util.Locale
import kotlin.math.roundToInt

object PersianTextNormalizer {
  private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

  private val synonymMap: Map<String, String> = mapOf(
    "گوشت گوسفندی" to "گوشت قرمز",
    "گوشت گوساله" to "گوشت قرمز",
    "گوشت خورشتی" to "گوشت قرمز",
    "گوشت چرخکرده" to "گوشت چرخ کرده",
    "گوشت چرخ شده" to "گوشت چرخ کرده",
    "گوشت" to "گوشت قرمز",
    "سینه مرغ" to "مرغ",
    "ران مرغ" to "مرغ",
    "فیله مرغ" to "مرغ",
    "گوشت مرغ" to "مرغ",
    "رب گوجه فرنگی" to "رب گوجه",
    "رب گوجه" to "رب گوجه",
    "رب" to "رب گوجه",
    "گوجه" to "گوجه فرنگی",
    "پیاز داغ" to "پیاز",
    "پیاز قرمز" to "پیاز",
    "پیاز زرد" to "پیاز",
    "سیر تازه" to "سیر",
    "حبه سیر" to "سیر",
    "برنج ایرانی" to "برنج",
    "برنج باسماتی" to "برنج",
    "برنج دودی" to "برنج",
    "زعفران دم کرده" to "زعفران",
    "زعفران ساییده" to "زعفران",
    "آبلیمو تازه" to "آبلیمو",
    "آب لیمو" to "آبلیمو",
    "لیمو ترش" to "لیمو",
    "لیمو عمانی" to "لیمو عمانی",
    "روغن مایع" to "روغن",
    "روغن سرخ کردنی" to "روغن",
    "روغن زیتون" to "روغن زیتون",
    "سبزی قورمه" to "سبزی خورشتی",
    "سبزی قرمه" to "سبزی خورشتی",
    "سبزی آش" to "سبزی آش",
    "سبزی کوکو" to "سبزی کوکو",
    "ماست چکیده" to "ماست",
    "ماست یونانی" to "ماست",
    "ماست ساده" to "ماست",
    "پنیر سفید" to "پنیر",
    "پنیر لیقوان" to "پنیر",
    "پنیر فتا" to "پنیر",
    "گردو خرد شده" to "گردو",
    "مغز گردو" to "گردو",
    "خلال پسته" to "پسته",
    "خلال بادام" to "بادام",
    "فلفل سیاه" to "فلفل",
    "فلفل قرمز" to "فلفل",
    "نمک دریا" to "نمک",
  )

  /**
   * Normalizes Persian/Arabic characters, removes diacritics and ZWNJ, and collapses whitespace.
   */
  fun normalize(input: String): String {
    if (input.isBlank()) return ""
    val sb = StringBuilder(input.length)
    for (ch in input.trim().lowercase(Locale.ROOT)) {
      when (ch) {
        'ي', 'ى', 'ئ' -> sb.append('ی')
        'ك' -> sb.append('ک')
        'ة', 'ۀ' -> sb.append('ه')
        'أ', 'إ', 'آ' -> sb.append('ا')
        '\u200C', '\u200D', '\uFEFF' -> sb.append(' ')
        '\u064B', '\u064C', '\u064D', '\u064E', '\u064F', '\u0650', '\u0651', '\u0652' -> Unit
        else -> sb.append(ch)
      }
    }
    return sb.toString().replace(Regex("\\s+"), " ").trim()
  }

  /**
   * Normalizes and maps known Persian culinary variants to a canonical key for matching.
   */
  fun canonicalKey(input: String): String {
    val norm = normalize(input)
    return synonymMap[norm] ?: norm
  }

  /**
   * Checks whether a pantry item name satisfies a recipe ingredient name using canonical matching
   * and safe substring containment for multi-word ingredients.
   */
  fun matchesIngredient(pantryName: String, recipeIngredientName: String): Boolean {
    val pNorm = normalize(pantryName)
    val rNorm = normalize(recipeIngredientName)
    if (pNorm.isEmpty() || rNorm.isEmpty()) return false

    val pCanon = canonicalKey(pNorm)
    val rCanon = canonicalKey(rNorm)
    if (pCanon == rCanon || pNorm == rNorm) return true

    val pTokens = pCanon.split(' ').filter { it.length >= 2 }
    val rTokens = rCanon.split(' ').filter { it.length >= 2 }
    if (pTokens.isEmpty() || rTokens.isEmpty()) return false

    return if (pTokens.size == 1 && rTokens.size > 1) {
      rTokens.first() == pTokens.first()
    } else if (rTokens.size == 1 && pTokens.size > 1) {
      pTokens.first() == rTokens.first()
    } else {
      false
    }
  }

  fun toPersianDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(persianDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun formatNumber(value: Double, isPersian: Boolean): String {
    val text = if (value % 1.0 == 0.0) {
      value.roundToInt().toString()
    } else {
      String.format(Locale.US, "%.1f", value).trimEnd('0').trimEnd('.')
    }
    return if (isPersian) toPersianDigits(text) else text
  }

  fun formatInt(value: Int, isPersian: Boolean): String {
    val text = value.toString()
    return if (isPersian) toPersianDigits(text) else text
  }

  fun formatDurationMinutes(minutes: Int, isPersian: Boolean): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return if (isPersian) {
      when {
        hours > 0 && mins > 0 -> "${toPersianDigits(hours.toString())} ساعت و ${toPersianDigits(mins.toString())} دقیقه"
        hours > 0 -> "${toPersianDigits(hours.toString())} ساعت"
        else -> "${toPersianDigits(mins.toString())} دقیقه"
      }
    } else {
      when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m"
        hours > 0 -> "${hours}h"
        else -> "${mins}m"
      }
    }
  }

  fun formatTimer(seconds: Int, isPersian: Boolean): String {
    val m = seconds / 60
    val s = seconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d", m, s)
    return if (isPersian) toPersianDigits(formatted) else formatted
  }
}
