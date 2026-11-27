package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.core.model.AppLanguage
import com.example.core.model.AppThemeMode
import com.example.core.model.IngredientCategory
import com.example.core.model.MeasurementUnit
import com.example.core.model.UnitSystem
import com.example.core.util.PersianTextNormalizer
import com.example.data.local.AppDatabase
import com.example.data.local.dao.PantryDao
import com.example.data.local.dao.RecipeDao
import com.example.data.local.dao.ShoppingDao
import com.example.data.local.entity.PantryItemEntity
import com.example.data.local.entity.RecipeIngredientEntity
import com.example.data.local.entity.RecipeStepEntity
import com.example.data.local.entity.ShoppingItemEntity
import com.example.data.local.entity.toDomain
import com.example.data.local.entity.toEntity
import com.example.data.preferences.SettingsDataStore
import com.example.data.seed.SeedLoader
import com.example.domain.model.AppSettings
import com.example.domain.model.PantryItem
import com.example.domain.model.Recipe
import com.example.domain.model.RecipeIngredient
import com.example.domain.model.ShoppingItem
import com.example.domain.repository.BackupRepository
import com.example.domain.repository.PantryRepository
import com.example.domain.repository.RecipeRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.repository.ShoppingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class PantryRepositoryImpl(
  private val pantryDao: PantryDao,
) : PantryRepository {
  override fun observeAllItems(): Flow<List<PantryItem>> =
    pantryDao.observeAll().map { list -> list.map { it.toDomain() } }

  override fun searchItems(query: String, category: IngredientCategory?): Flow<List<PantryItem>> {
    val sanitizedFts = buildFtsPrefixQuery(query)
    val baseFlow = if (sanitizedFts != null) {
      pantryDao.searchFts(sanitizedFts)
    } else {
      pantryDao.observeAll()
    }
    return baseFlow.map { list ->
      list
        .map { it.toDomain() }
        .filter { category == null || it.category == category }
    }
  }

  override suspend fun upsertItem(item: PantryItem): Long {
    val normalized = PersianTextNormalizer.canonicalKey(item.name)
    if (item.id == 0L) {
      val existing = pantryDao.findByNormalizedName(normalized)
      if (existing != null && existing.unit == item.unit.key) {
        val updated = existing.copy(
          quantity = existing.quantity + item.quantity,
          expiryDateEpochDay = item.expiryEpochDay ?: existing.expiryDateEpochDay,
          updatedAt = System.currentTimeMillis(),
        )
        return pantryDao.upsert(updated)
      }
    }
    return pantryDao.upsert(item.toEntity())
  }

  override suspend fun insertItems(items: List<PantryItem>) {
    items.forEach { upsertItem(it) }
  }

  override suspend fun deleteItem(id: Long) {
    pantryDao.deleteById(id)
  }

  override suspend fun adjustQuantity(id: Long, delta: Double) {
    val existing = pantryDao.findById(id) ?: return
    val newQty = (existing.quantity + delta).coerceAtLeast(0.0)
    if (newQty <= 0.0) {
      pantryDao.deleteById(id)
    } else {
      pantryDao.upsert(
        existing.copy(
          quantity = newQty,
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }
}

class RecipeRepositoryImpl(
  private val recipeDao: RecipeDao,
  private val seedLoader: SeedLoader,
) : RecipeRepository {
  override fun observeAllRecipes(): Flow<List<Recipe>> =
    recipeDao.observeAllWithDetails().map { list -> list.map { it.toDomain() } }

  override fun observeRecipeById(id: Long): Flow<Recipe?> =
    recipeDao.observeByIdWithDetails(id).map { it?.toDomain() }

  override fun searchRecipesFts(query: String): Flow<List<Recipe>> {
    val ftsQuery = buildFtsPrefixQuery(query)
    return if (ftsQuery == null) {
      observeAllRecipes()
    } else {
      recipeDao.searchFts(ftsQuery).map { list -> list.map { it.toDomain() } }
    }
  }

  override suspend fun addCustomRecipe(recipe: Recipe): Long {
    val entity = recipe.copy(isCustom = true).toEntity()
    val ingredientEntities = recipe.ingredients.mapIndexed { idx, ing ->
      RecipeIngredientEntity(
        recipeId = 0,
        name = ing.name.trim(),
        normalizedName = PersianTextNormalizer.canonicalKey(ing.name),
        quantity = ing.quantity,
        unit = ing.unit.key,
        isEssential = ing.isEssential,
        isOptional = ing.isOptional,
        sortOrder = idx,
      )
    }
    val stepEntities = recipe.steps.mapIndexed { idx, step ->
      RecipeStepEntity(
        recipeId = 0,
        stepNumber = idx + 1,
        instruction = step.instruction.trim(),
        durationSeconds = step.durationSeconds,
      )
    }
    return recipeDao.insertFullRecipe(entity, ingredientEntities, stepEntities)
  }

  override suspend fun deleteCustomRecipe(id: Long) {
    recipeDao.deleteCustomRecipe(id)
  }

  override suspend fun ensureSeeded() {
    seedLoader.seedIfEmpty()
  }

  override suspend fun resetToSeed() {
    seedLoader.resetAndReseed()
  }
}

class ShoppingRepositoryImpl(
  private val database: AppDatabase,
  private val shoppingDao: ShoppingDao,
  private val pantryDao: PantryDao,
) : ShoppingRepository {
  override fun observeAllItems(): Flow<List<ShoppingItem>> =
    shoppingDao.observeAll().map { list -> list.map { it.toDomain() } }

  override suspend fun addItem(item: ShoppingItem): Long {
    val norm = PersianTextNormalizer.canonicalKey(item.name)
    val existing = shoppingDao.findUncheckedByNormalizedName(norm)
    return if (existing != null && existing.unit == item.unit.key) {
      shoppingDao.upsert(existing.copy(quantity = existing.quantity + item.quantity))
    } else {
      shoppingDao.upsert(item.toEntity())
    }
  }

  override suspend fun addMissingIngredients(recipeId: Long, ingredients: List<RecipeIngredient>) {
    database.withTransaction {
      ingredients.forEach { ing ->
        val norm = PersianTextNormalizer.canonicalKey(ing.name)
        val existing = shoppingDao.findUncheckedByNormalizedName(norm)
        if (existing != null && existing.unit == ing.unit.key) {
          shoppingDao.upsert(existing.copy(quantity = existing.quantity + ing.quantity))
        } else {
          shoppingDao.upsert(
            ShoppingItemEntity(
              name = ing.name.trim(),
              normalizedName = norm,
              category = guessCategory(ing.name).key,
              quantity = ing.quantity,
              unit = ing.unit.key,
              sourceRecipeId = recipeId,
              isChecked = false,
              createdAt = System.currentTimeMillis(),
            )
          )
        }
      }
    }
  }

  override suspend fun toggleChecked(id: Long, isChecked: Boolean) {
    shoppingDao.updateChecked(id, isChecked)
  }

  override suspend fun deleteItem(id: Long) {
    shoppingDao.deleteById(id)
  }

  override suspend fun clearChecked() {
    shoppingDao.deleteChecked()
  }

  override suspend fun moveCheckedToPantry(): Int {
    val checked = shoppingDao.getCheckedOnce()
    if (checked.isEmpty()) return 0
    val now = System.currentTimeMillis()
    database.withTransaction {
      checked.forEach { item ->
        val existingPantry = pantryDao.findByNormalizedName(item.normalizedName)
        if (existingPantry != null && existingPantry.unit == item.unit) {
          pantryDao.upsert(
            existingPantry.copy(
              quantity = existingPantry.quantity + item.quantity,
              updatedAt = now,
            )
          )
        } else {
          val category = IngredientCategory.fromKey(item.category)
          pantryDao.upsert(
            PantryItemEntity(
              name = item.name,
              normalizedName = item.normalizedName,
              category = category.key,
              quantity = item.quantity,
              unit = item.unit,
              expiryDateEpochDay = null,
              emoji = category.defaultEmoji,
              createdAt = now,
              updatedAt = now,
            )
          )
        }
      }
      shoppingDao.deleteChecked()
    }
    return checked.size
  }

  private fun guessCategory(name: String): IngredientCategory {
    val norm = PersianTextNormalizer.normalize(name)
    return when {
      norm.contains("گوشت") || norm.contains("مرغ") || norm.contains("ماهی") -> IngredientCategory.MEAT
      norm.contains("ماست") || norm.contains("پنیر") || norm.contains("شیر") || norm.contains("تخم") || norm.contains("کره") -> IngredientCategory.DAIRY
      norm.contains("برنج") || norm.contains("عدس") || norm.contains("لوبیا") || norm.contains("لپه") || norm.contains("ارد") -> IngredientCategory.GRAINS
      norm.contains("زعفران") || norm.contains("زردچوبه") || norm.contains("نمک") || norm.contains("فلفل") || norm.contains("ادویه") -> IngredientCategory.SPICES
      norm.contains("روغن") || norm.contains("رب") -> IngredientCategory.OILS
      norm.contains("زرشک") || norm.contains("گردو") || norm.contains("پسته") || norm.contains("بادام") -> IngredientCategory.FRUITS
      norm.contains("پیاز") || norm.contains("سیر") || norm.contains("سبزی") || norm.contains("گوجه") || norm.contains("سیب زمینی") -> IngredientCategory.VEGETABLES
      else -> IngredientCategory.OTHER
    }
  }
}

class SettingsRepositoryImpl(
  private val dataStore: SettingsDataStore,
) : SettingsRepository {
  override val settings: Flow<AppSettings> = dataStore.settingsFlow
  override suspend fun setThemeMode(mode: AppThemeMode) = dataStore.setThemeMode(mode)
  override suspend fun setLanguage(language: AppLanguage) = dataStore.setLanguage(language)
  override suspend fun setUnitSystem(unitSystem: UnitSystem) = dataStore.setUnitSystem(unitSystem)
}

@Serializable
data class BackupPayloadDto(
  val version: Int = 1,
  val exportedAt: Long,
  val pantryItems: List<BackupPantryDto>,
  val shoppingItems: List<BackupShoppingDto>,
  val customRecipes: List<BackupRecipeDto>,
)

@Serializable
data class BackupPantryDto(
  val name: String,
  val category: String,
  val quantity: Double,
  val unit: String,
  val expiryEpochDay: Long? = null,
  val emoji: String,
)

@Serializable
data class BackupShoppingDto(
  val name: String,
  val category: String,
  val quantity: Double,
  val unit: String,
  val isChecked: Boolean,
)

@Serializable
data class BackupRecipeDto(
  val title: String,
  val titleEn: String = "",
  val description: String,
  val prepTimeMinutes: Int,
  val cookTimeMinutes: Int,
  val difficulty: String,
  val servings: Int,
  val tags: List<String> = emptyList(),
  val isVegetarian: Boolean = false,
  val ingredients: List<BackupIngredientDto>,
  val steps: List<BackupStepDto>,
)

@Serializable
data class BackupIngredientDto(
  val name: String,
  val quantity: Double,
  val unit: String,
  val isEssential: Boolean,
  val isOptional: Boolean,
)

@Serializable
data class BackupStepDto(
  val instruction: String,
  val durationSeconds: Int? = null,
)

class BackupRepositoryImpl(
  private val context: Context,
  private val database: AppDatabase,
  private val pantryDao: PantryDao,
  private val shoppingDao: ShoppingDao,
  private val recipeDao: RecipeDao,
) : BackupRepository {
  private val json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
  }

  override suspend fun exportToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val pantry = pantryDao.getAllOnce().map {
        BackupPantryDto(
          name = it.name,
          category = it.category,
          quantity = it.quantity,
          unit = it.unit,
          expiryEpochDay = it.expiryDateEpochDay,
          emoji = it.emoji,
        )
      }
      val shopping = shoppingDao.getAllOnce().map {
        BackupShoppingDto(
          name = it.name,
          category = it.category,
          quantity = it.quantity,
          unit = it.unit,
          isChecked = it.isChecked,
        )
      }
      val customRecipes = recipeDao.getCustomRecipesOnce().map { r ->
        val domain = r.toDomain()
        BackupRecipeDto(
          title = domain.title,
          titleEn = domain.titleEn,
          description = domain.description,
          prepTimeMinutes = domain.prepTimeMinutes,
          cookTimeMinutes = domain.cookTimeMinutes,
          difficulty = domain.difficulty.key,
          servings = domain.servings,
          tags = domain.tags,
          isVegetarian = domain.isVegetarian,
          ingredients = domain.ingredients.map {
            BackupIngredientDto(it.name, it.quantity, it.unit.key, it.isEssential, it.isOptional)
          },
          steps = domain.steps.map { BackupStepDto(it.instruction, it.durationSeconds) },
        )
      }
      val payload = BackupPayloadDto(
        exportedAt = System.currentTimeMillis(),
        pantryItems = pantry,
        shoppingItems = shopping,
        customRecipes = customRecipes,
      )
      val encoded = json.encodeToString(payload)
      context.contentResolver.openOutputStream(uri)?.use { stream ->
        stream.write(encoded.toByteArray(Charsets.UTF_8))
      } ?: error("Cannot open output stream")
      Unit
    }
  }

  override suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
        it.readText()
      } ?: error("Cannot open input stream")

      val payload = json.decodeFromString<BackupPayloadDto>(raw)
      val now = System.currentTimeMillis()
      database.withTransaction {
        pantryDao.deleteAll()
        shoppingDao.deleteAll()

        payload.pantryItems.forEach { dto ->
          pantryDao.upsert(
            PantryItemEntity(
              name = dto.name,
              normalizedName = PersianTextNormalizer.canonicalKey(dto.name),
              category = IngredientCategory.fromKey(dto.category).key,
              quantity = dto.quantity,
              unit = MeasurementUnit.fromKey(dto.unit).key,
              expiryDateEpochDay = dto.expiryEpochDay,
              emoji = dto.emoji,
              createdAt = now,
              updatedAt = now,
            )
          )
        }
        payload.shoppingItems.forEach { dto ->
          shoppingDao.upsert(
            ShoppingItemEntity(
              name = dto.name,
              normalizedName = PersianTextNormalizer.canonicalKey(dto.name),
              category = IngredientCategory.fromKey(dto.category).key,
              quantity = dto.quantity,
              unit = MeasurementUnit.fromKey(dto.unit).key,
              sourceRecipeId = null,
              isChecked = dto.isChecked,
              createdAt = now,
            )
          )
        }
        payload.customRecipes.forEach { dto ->
          val recipe = Recipe(
            title = dto.title,
            titleEn = dto.titleEn,
            description = dto.description,
            prepTimeMinutes = dto.prepTimeMinutes,
            cookTimeMinutes = dto.cookTimeMinutes,
            difficulty = com.example.core.model.Difficulty.fromKey(dto.difficulty),
            servings = dto.servings,
            tags = dto.tags,
            isVegetarian = dto.isVegetarian,
            isCustom = true,
            createdAt = now,
          )
          val ingEntities = dto.ingredients.mapIndexed { idx, ing ->
            RecipeIngredientEntity(
              recipeId = 0,
              name = ing.name,
              normalizedName = PersianTextNormalizer.canonicalKey(ing.name),
              quantity = ing.quantity,
              unit = MeasurementUnit.fromKey(ing.unit).key,
              isEssential = ing.isEssential,
              isOptional = ing.isOptional,
              sortOrder = idx,
            )
          }
          val stepEntities = dto.steps.mapIndexed { idx, step ->
            RecipeStepEntity(
              recipeId = 0,
              stepNumber = idx + 1,
              instruction = step.instruction,
              durationSeconds = step.durationSeconds,
            )
          }
          recipeDao.insertFullRecipe(recipe.toEntity(), ingEntities, stepEntities)
        }
      }
      Unit
    }
  }
}

internal fun buildFtsPrefixQuery(rawQuery: String): String? {
  val tokens = rawQuery
    .replace(Regex("[\"*():^\\-]"), " ")
    .trim()
    .split(Regex("\\s+"))
    .filter { it.isNotBlank() }
  if (tokens.isEmpty()) return null
  return tokens.joinToString(" ") { "${it}*" }
}
