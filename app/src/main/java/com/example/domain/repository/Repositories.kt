package com.example.domain.repository

import android.net.Uri
import com.example.core.model.AppLanguage
import com.example.core.model.AppThemeMode
import com.example.core.model.IngredientCategory
import com.example.core.model.UnitSystem
import com.example.domain.model.AppSettings
import com.example.domain.model.PantryItem
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeIngredient
import com.example.domain.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

interface PantryRepository {
  fun observeAllItems(): Flow<List<PantryItem>>
  fun searchItems(query: String, category: IngredientCategory?): Flow<List<PantryItem>>
  suspend fun upsertItem(item: PantryItem): Long
  suspend fun insertItems(items: List<PantryItem>)
  suspend fun deleteItem(id: Long)
  suspend fun adjustQuantity(id: Long, delta: Double)
}

interface RecipeRepository {
  fun observeAllRecipes(): Flow<List<Recipe>>
  fun observeRecipeById(id: Long): Flow<Recipe?>
  fun searchRecipesFts(query: String): Flow<List<Recipe>>
  suspend fun addCustomRecipe(recipe: Recipe): Long
  suspend fun deleteCustomRecipe(id: Long)
  suspend fun ensureSeeded()
  suspend fun resetToSeed()
}

interface ShoppingRepository {
  fun observeAllItems(): Flow<List<ShoppingItem>>
  suspend fun addItem(item: ShoppingItem): Long
  suspend fun addMissingIngredients(recipeId: Long, ingredients: List<RecipeIngredient>)
  suspend fun toggleChecked(id: Long, isChecked: Boolean)
  suspend fun deleteItem(id: Long)
  suspend fun clearChecked()
  suspend fun moveCheckedToPantry(): Int
}

interface SettingsRepository {
  val settings: Flow<AppSettings>
  suspend fun setThemeMode(mode: AppThemeMode)
  suspend fun setLanguage(language: AppLanguage)
  suspend fun setUnitSystem(unitSystem: UnitSystem)
}

interface BackupRepository {
  suspend fun exportToUri(uri: Uri): Result<Unit>
  suspend fun importFromUri(uri: Uri): Result<Unit>
}
